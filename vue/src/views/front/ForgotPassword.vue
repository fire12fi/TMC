<template>
    <div class="forgot-container">
        <div class="left-section">
            <img src="../../assets/login.jpg" alt="登录插画" class="illustration" />
        </div>
        <div class="right-section">
            <el-card class="forgot-card">
                <div slot="header" class="card-header">
                    <span>忘记密码</span>
                    <el-button type="text" @click="goBack" style="float: right; padding: 3px 0">返回登录</el-button>
                </div>
                <div class="content">
                    <p class="info-text">如您忘记了密码，请联系管理员重置密码</p>
                    <div class="contact-box">
                        <i class="el-icon-phone"></i>
                        <span class="contact-label">联系电话：</span>
                        <span class="contact-value">1008611</span>
                    </div>
                </div>
            </el-card>
        </div>
    </div>
</template>

<script>
export default {
    name: 'ForgotPassword',
    methods: {
        goBack() {
            this.$router.push('/login')
        }
    }
}
</script>

<style scoped>
html, body {
    height: 100%;
    margin: 0;
    padding: 0;
}

.forgot-container {
    display: flex;
    width: 100%;
    height: 100vh;
}

.left-section {
    flex: 6;
    background-color: #1f2937;
    position: relative;
    overflow: hidden;
}

.illustration {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    object-fit: cover;
    opacity: 0.9;
}

.right-section {
    flex: 4;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 20px;
    background-color: #fff;
    box-sizing: border-box;
}

.forgot-card {
    width: 400px;
}

.card-header {
    font-size: 18px;
    font-weight: bold;
    color: #303133;
}

.content {
    padding: 20px 0;
}

.info-text {
    font-size: 14px;
    color: #606266;
    margin-bottom: 30px;
    line-height: 1.6;
}

.contact-box {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 30px;
    background-color: #f5f7fa;
    border-radius: 8px;
}

.contact-box i {
    font-size: 24px;
    color: #409eff;
    margin-right: 10px;
}

.contact-label {
    font-size: 16px;
    color: #606266;
}

.contact-value {
    font-size: 20px;
    font-weight: bold;
    color: #ff6700;
}
</style>
