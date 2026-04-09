package com.example.screenshooter.manager

import android.webkit.WebSettings
import android.webkit.WebView
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature

/**
 * WebView 浏览器伪装工具
 *
 * 目标：让 H5 页面无法通过常见指纹检测手段识别出当前运行在 WebView/模拟器中。
 * 覆盖范围：
 *  - User-Agent 伪装（去掉 "wv" 标识，伪装成 Chrome）
 *  - navigator 属性覆盖（webdriver、plugins、languages、platform 等）
 *  - window.chrome 对象注入
 *  - Permissions API 伪装
 *  - WebGL 渲染器信息覆盖
 *
 * 截图无感知说明：
 *  - webView.draw(canvas) 是纯 Android 绘图操作，不经过 JS 引擎，不触发任何 JS 事件
 *  - 截图在主线程执行但不改变 Activity/WebView 的可见性状态
 *  - 因此 visibilitychange / blur / focus 等事件不会被触发
 */
object BrowserSpoofHelper {

    /**
     * 构造伪装 User-Agent。
     * 取系统默认 UA，移除 "wv" 标记，并确保包含标准 Chrome UA 格式。
     */
    fun buildSpoofedUserAgent(webView: WebView): String {
        val defaultUa = WebSettings.getDefaultUserAgent(webView.context)
        // 移除 WebView 特有标记："; wv" 和 "Version/x.x "
        return defaultUa
            .replace("; wv", "")
            .replace(Regex("Version/\\d+\\.\\d+ "), "")
    }

    /**
     * 注册 document-start 级别的伪装脚本。
     * 使用 WebViewCompat.addDocumentStartJavaScript（API 要求 WebView 83+），
     * 确保脚本在页面任何 JS 执行之前运行，覆盖所有检测点。
     * 若设备不支持该 API，回退到 onPageStarted 注入（见 MainActivity）。
     */
    fun installDocumentStartScript(webView: WebView) {
        if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
            WebViewCompat.addDocumentStartJavaScript(
                webView,
                getSpoofScript(),
                setOf("*") // 对所有域名生效
            )
        }
        // 不支持时由 WebViewClient.onPageStarted 作为兜底
    }

    /**
     * 返回需要在每个页面加载前注入的 JavaScript。
     * 使用 Object.defineProperty 覆盖只读属性，防止 H5 检测。
     */
    fun getSpoofScript(): String = """
(function() {
    // ── 1. 隐藏 webdriver 标志 ──────────────────────────────────────────
    Object.defineProperty(navigator, 'webdriver', {
        get: () => undefined,
        configurable: true
    });

    // ── 2. 伪造 plugins（真实 Chrome 有多个插件） ──────────────────────
    const fakePlugins = [
        { name: 'Chrome PDF Plugin',    filename: 'internal-pdf-viewer',  description: 'Portable Document Format' },
        { name: 'Chrome PDF Viewer',    filename: 'mhjfbmdgcfjbbpaeojofohoefgiehjai', description: '' },
        { name: 'Native Client',        filename: 'internal-nacl-plugin',  description: '' }
    ];
    const pluginArray = Object.create(PluginArray.prototype);
    fakePlugins.forEach((p, i) => {
        const plugin = Object.create(Plugin.prototype);
        Object.defineProperty(plugin, 'name',        { get: () => p.name });
        Object.defineProperty(plugin, 'filename',    { get: () => p.filename });
        Object.defineProperty(plugin, 'description', { get: () => p.description });
        Object.defineProperty(plugin, 'length',      { get: () => 0 });
        pluginArray[i] = plugin;
    });
    Object.defineProperty(pluginArray, 'length', { get: () => fakePlugins.length });
    Object.defineProperty(navigator, 'plugins', { get: () => pluginArray });

    // ── 3. 伪造 mimeTypes ──────────────────────────────────────────────
    const fakeMimes = [
        { type: 'application/pdf',       suffixes: 'pdf',  description: 'Portable Document Format' },
        { type: 'application/x-google-chrome-pdf', suffixes: 'pdf', description: 'Portable Document Format' }
    ];
    const mimeArray = Object.create(MimeTypeArray.prototype);
    fakeMimes.forEach((m, i) => {
        const mime = Object.create(MimeType.prototype);
        Object.defineProperty(mime, 'type',        { get: () => m.type });
        Object.defineProperty(mime, 'suffixes',    { get: () => m.suffixes });
        Object.defineProperty(mime, 'description', { get: () => m.description });
        mimeArray[i] = mime;
    });
    Object.defineProperty(mimeArray, 'length', { get: () => fakeMimes.length });
    Object.defineProperty(navigator, 'mimeTypes', { get: () => mimeArray });

    // ── 4. 语言 & 平台 ────────────────────────────────────────────────
    Object.defineProperty(navigator, 'languages', { get: () => ['zh-CN', 'zh', 'en-US', 'en'] });
    Object.defineProperty(navigator, 'platform',  { get: () => 'Linux armv8l' });

    // ── 5. window.chrome 对象（真实 Chrome 必有） ─────────────────────
    if (!window.chrome) {
        Object.defineProperty(window, 'chrome', {
            value: {
                app: { isInstalled: false, InstallState: {}, RunningState: {} },
                runtime: {
                    PlatformOs: { MAC: 'mac', WIN: 'win', ANDROID: 'android', CROS: 'cros', LINUX: 'linux', OPENBSD: 'openbsd' },
                    PlatformArch: { ARM: 'arm', X86_32: 'x86-32', X86_64: 'x86-64' },
                    RequestUpdateCheckStatus: { THROTTLED: 'throttled', NO_UPDATE: 'no_update', UPDATE_AVAILABLE: 'update_available' },
                    OnInstalledReason: { INSTALL: 'install', UPDATE: 'update', CHROME_UPDATE: 'chrome_update', SHARED_MODULE_UPDATE: 'shared_module_update' },
                    OnRestartRequiredReason: { APP_UPDATE: 'app_update', OS_UPDATE: 'os_update', PERIODIC: 'periodic' }
                }
            },
            writable: false,
            configurable: false
        });
    }

    // ── 6. Permissions API 伪装（避免 query 返回 denied 暴露身份） ────
    if (navigator.permissions && navigator.permissions.query) {
        const origQuery = navigator.permissions.query.bind(navigator.permissions);
        navigator.permissions.query = (parameters) => {
            if (parameters.name === 'notifications') {
                return Promise.resolve({ state: Notification.permission, onchange: null });
            }
            return origQuery(parameters);
        };
    }

    // ── 7. WebGL 渲染器信息覆盖 ───────────────────────────────────────
    const getParameterOrig = WebGLRenderingContext.prototype.getParameter;
    WebGLRenderingContext.prototype.getParameter = function(parameter) {
        // UNMASKED_VENDOR_WEBGL
        if (parameter === 37445) return 'Google Inc. (Qualcomm)';
        // UNMASKED_RENDERER_WEBGL
        if (parameter === 37446) return 'ANGLE (Qualcomm, Adreno (TM) 650, OpenGL ES 3.2)';
        return getParameterOrig.call(this, parameter);
    };

    // ── 8. 隐藏 Android WebView 特有的 userAgentData ─────────────────
    if (navigator.userAgentData) {
        try {
            Object.defineProperty(navigator, 'userAgentData', {
                get: () => ({
                    brands: [
                        { brand: 'Chromium', version: '124' },
                        { brand: 'Google Chrome', version: '124' },
                        { brand: 'Not-A.Brand', version: '99' }
                    ],
                    mobile: true,
                    platform: 'Android',
                    getHighEntropyValues: () => Promise.resolve({})
                })
            });
        } catch(e) { /* 部分属性不可覆盖，忽略 */ }
    }
})();
""".trimIndent()
}
