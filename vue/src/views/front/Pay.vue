<template>
    <div style="max-width: 500px; margin: 50px auto; padding: 20px;">
        <el-card shadow="hover">
            <div slot="header" class="clearfix">
                <span style="font-size: 18px; font-weight: bold">订单支付</span>
            </div>

            <!-- 订单信息 -->
            <div style="margin-bottom: 20px; line-height: 2;">
                <div><b>订单号：</b> {{ $route.query.orderNo }}</div>
                <div><b>商品名称：</b> {{ $route.query.name }}</div>
                <div><b>支付金额：</b>
                    <span style="color: red; font-size: 20px; font-weight: bold">
            ¥{{ $route.query.price }}
          </span>
                </div>
            </div>

            <!-- 支付方式切换 -->
            <el-radio-group v-model="payType" style="margin-bottom: 20px">
                <el-radio label="wechat">微信支付</el-radio>
                <el-radio label="alipay">支付宝</el-radio>
            </el-radio-group>

            <!-- 收款码 -->
            <div v-if="payType" style="text-align: center; margin: 20px 0;">
                <div style="font-weight: bold; margin-bottom: 10px">
                    {{ payType === 'wechat' ? '微信扫码支付' : '支付宝扫码支付' }}
                </div>
                <img
                        :src="payType === 'wechat' ? wechatQr : alipayQr"
                        style="width: 260px; height: 260px; border: 1px solid #eee;"
                >
                <div style="margin-top: 10px; color: #666">
                    请使用 {{ payType === 'wechat' ? '微信' : '支付宝' }} 扫描二维码完成支付
                </div>
            </div>

            <!-- 按钮 -->
            <div style="text-align: center; margin-top: 30px">
                <el-button @click="$router.back()">返回订单</el-button>
                <el-button type="primary" @click="paySuccess()">
                    已完成支付
                </el-button>

            </div>
        </el-card>
    </div>
</template>

<script>
export default {
    name: "Pay",
    data() {
        return {
            payType: '', // wechat / alipay
            wechatQr: "https://img2.baidu.com/it/u=2960572808,1672370491&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=666",
            alipayQr: "https://img2.baidu.com/it/u=3576338094,1878027006&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500",
        };
    },
    methods: {
    
        paySuccess() {
            // 从路由拿订单ID（你跳转时带过来的，绝对正确）
            const orderId = this.$route.query.orderId;

            // 向后端发请求
            this.$request.post('/orders/paySuccess', null, {
                params: { id: orderId }
            }).then(res => {
                if (res.code === '200') {
                    this.$notify.success({
                        title: "成功",
                        message: "支付成功！"
                    });

                    // 跳回订单页
                    setTimeout(() => {
                        this.$router.push("/front/order");
                    }, 1500);
                }
            });
        }


    },
};
</script>