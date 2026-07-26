// 导入Vue CLI的配置函数
const { defineConfig } = require('@vue/cli-service')

// 导出Vue项目的配置对象
module.exports = defineConfig({
    //  transpileDependencies：是否对node_modules中的依赖进行Babel转译
    //  设置为true时，会将依赖中不兼容的ES6+语法转换为ES5，确保低版本浏览器兼容
    transpileDependencies: true,

    // 开发服务器配置（npm run serve时生效）
    devServer: {
        port: 8080,  // 设置开发环境启动的端口号为8080（默认8080，可根据需要修改）
        // 新增：跨域代理配置（核心解决CORS问题）
        proxy: {
            // 匹配所有以 /api 开头的请求，转发到后端
            '/api': {
                target: 'http://localhost:9999', // 你的后端真实地址（必须和后端端口一致）
                changeOrigin: true, // 开启跨域代理（关键：让后端认为请求来自本地，而非8080）
                pathRewrite: { '^/api': '' } // 去掉请求路径中的 /api 前缀（转发给后端时还原为原路径）
            }
        }
    },

    // 链式操作Webpack配置（更精细地定制Webpack行为）
    chainWebpack: config => {
        // 配置标题
        config.plugin('html').tap(args => {
            args[0].title = "中药在线商城系统";
            return args;
        })
    }
})