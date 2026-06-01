var exec = require('cordova/exec');

module.exports = {
    execAsync(func, param) {
        var args = Array.prototype.slice.call(arguments);
        return new Promise(function(resolve) {
            args.unshift('Kuaishou');
            args.unshift(function() {
                resolve(false);
            });
            args.unshift(function() {
                resolve(true);
            });
            exec.apply(this, args);
        });
    },

    /**
     * 初始化快手监测 SDK
     *
     * @param {string} appId 快手平台申请的 appId
     * @param {string} appName 申请 appId 时填写的英文 appName
     * @param {string} appChannel 渠道号
     * @param {boolean} enableDebug 是否开启日志
     */
    init(appId, appName, appChannel, enableDebug) {
        appChannel = appChannel || '';
        enableDebug = !!enableDebug;
        return this.execAsync('init', [appId, appName, appChannel, enableDebug]);
    },

    /**
     * 注册账号事件
     *
     * 快手 SDK 标准接口无 userId 参数，这里保留参数只是为了和其它渠道插件调用风格一致。
     */
    onRegister(userId) {
        return this.execAsync('onRegister', [userId || '']);
    },

    /**
     * 请求进入游戏的时候调用
     */
    onPageResume() {
        return this.execAsync('onPageResume');
    },

    /**
     * 付费事件
     *
     * @param {number} amount 付费金额，单位元
     */
    onPay(amount) {
        amount = Number(amount) || 0;
        return this.execAsync('onPay', [amount]);
    },

    /**
     * 可选：离开游戏页面时调用，用于结束页面停留时长统计。
     */
    onPagePause() {
        return this.execAsync('onPagePause');
    },
}