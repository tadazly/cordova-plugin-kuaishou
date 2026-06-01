declare namespace Kuaishou {
    /**
     * 初始化快手监测 SDK
     *
     * @param appId 快手平台申请的 appId
     * @param appName 申请 appId 时填写的英文 appName
     * @param appChannel 渠道号
     * @param enableDebug 是否开启日志，默认 false
     */
    function init(
        appId?: string,
        appName?: string,
        appChannel?: string,
        enableDebug?: boolean
    ): Promise<boolean>;

    /**
     * 注册账号事件
     *
     * 快手 SDK 标准接口无 userId 参数，保留该参数用于兼容其它渠道插件调用风格。
     */
    function onRegister(userId?: string): Promise<boolean>;

    /**
     * 请求进入游戏的时候调用
     *
     * 当前 Android 原生层映射到 TurboAgent.onPageResume()。
     */
    function onPageResume(): Promise<boolean>;

    /**
     * 付费事件
     *
     * @param amount 付费金额，单位元
     */
    function onPay(amount: number): Promise<boolean>;

    /**
     * 可选：离开游戏页面时调用，用于结束页面停留时长统计。
     */
    function onPagePause(): Promise<boolean>;
}

export = Kuaishou;