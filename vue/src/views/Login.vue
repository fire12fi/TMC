<template>
    <div class="login-container">
        <div class="left-section">
<!--            <p class="descr">欢迎来到中药在线商城！</p>-->
            <img src="../assets/login.jpg" alt="登录插画" class="illustration" />
        </div>
        <div class="right-section">
            <h1 class="welcome-title">欢迎登录</h1>
            <div class="login-type-wrapper">
                <p class="login-type">账号密码登录</p>
            </div>
            <el-form :model="user" :rules="rules" ref="loginRef" class="login-form">
                <el-form-item prop="username">
                    <el-input v-model="user.username" size="medium" placeholder="请输入账号" prefix-icon="el-icon-user"></el-input>
                </el-form-item>
                <el-form-item prop="password">
                    <el-input v-model="user.password" size="medium" type="password" placeholder="请输入密码" prefix-icon="el-icon-lock" show-password></el-input>
                </el-form-item>
                <el-form-item prop="role">
                    <el-select v-model="user.role" placeholder="请选择角色" style="width: 100%">
                        <el-option label="管理员" value="ADMIN"></el-option>
                        <el-option label="药师" value="DOCTOR"></el-option>
                        <el-option label="用户" value="USER"></el-option>
                    </el-select>
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" class="login-btn" @click="login">登录</el-button>
                </el-form-item>
                <div class="links">
                    <div style="margin-left: 10px"><a href="/register">注册账号</a></div>
                    <div style="margin-left: auto"><a href="/forgotPassword">忘记密码？</a></div>
                </div>
            </el-form>
        </div>

        <el-dialog title="忘记密码" :visible.sync="forgetPassDialogVis" width="30%">
            <el-form :model="forgetUserForm" label-width="80px">
                <el-form-item label="用户名">
                    <el-input v-model="forgetUserForm.username" autocomplete="off" placeholder="请输入用户名"></el-input>
                </el-form-item>
                <el-form-item label="手机号">
                    <el-input v-model="forgetUserForm.phone" autocomplete="off" placeholder="请输入手机号"></el-input>
                </el-form-item>
            </el-form>
            <div slot="footer" class="dialog-footer">
                <el-button @click="forgetPassDialogVis = false">取 消</el-button>
                <el-button type="primary" @click="resetPassword">确 定</el-button>
            </div>
        </el-dialog>
    </div>
</template>

<script>
export default {
    name: 'Login',
    data() {
        return {
            forgetUserForm: {},
            forgetPassDialogVis: false,
            user: {
                username: '',
                password: '',
                role: ''
            },
            rules: {
                username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
                password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
                role: [{ required: true, message: '请选择角色', trigger: 'change' }]
            }
        }
    },
    methods: {
        handleForgetPass() {
            this.forgetUserForm = {}
            this.forgetPassDialogVis = true
        },
        resetPassword() {
            this.$request.put('/password', this.forgetUserForm).then(res => {
                if (res.code === '200') {
                    this.$message.success('重置成功')
                    this.forgetPassDialogVis = false
                } else {
                    this.$notify.error({ title: '失败', message: res.msg, showClose: false, duration: 2000 })
                }
            })
        },
        login() {
            this.$refs.loginRef.validate((valid) => {
                if (valid) {
                    this.$request.post('/login', this.user).then(res => {


                        if (res.code === '200') {
                            // 2. 核心修复：存储用户信息到 localStorage + 同步到当前组件/全局
                            const userInfo = res.data; // 确认 res.data 是完整的用户信息（包含id、username、phone等）
                            localStorage.setItem('user', JSON.stringify(userInfo));
                            localStorage.setItem('token', userInfo.token || res.token || '');

                            // 关键：如果没有用 Vuex，就把用户信息存到 Vue 原型/当前组件（二选一）
                            // 方案A：存到 Vue 原型（全局可用，推荐）
                            this.$root.user = userInfo;

                            // 3. 跳转页面（修复：加入 DOCTOR 角色）
                            const targetPath = userInfo.role === 'ADMIN' ? '/home' :
                                userInfo.role === 'DOCTOR' ? '/doctor/consultreply' : '/front/home';
                            this.$router.push(targetPath);

                            // 4. 登录成功提示
                            this.$notify.success({
                                title: '成功',
                                message: '登录成功',
                                showClose: false,
                                duration: 2000
                            });
                        } else {
                            this.$notify.error({
                                message: res.msg || '登录失败，请重试',
                                showClose: false,
                                duration: 2000
                            });
                        }


                    })
                }
            })
        }
    }
}
</script>

<style scoped>
/* 第一步：先保证页面根节点满屏（必须加，否则所有高度设置无效） */
html, body {
    height: 100%;
    margin: 0;
    padding: 0;
}

/* 第二步：登录页外层容器（核心！必须设置Flex+100%高度） */
/* 注意：这个类名要和你登录页模板的外层div类名一致，比如login-container */
.login-container {
    display: flex; /* 左右分栏的核心Flex布局 */
    width: 100%;
    height: 100vh; /* 撑满整个视口高度，替代100%更稳定 */
}

/* 左侧区域：修复定位+层级，保证可见 */
.left-section {
    flex: 6; /* 左侧占6份，右侧4份 */
    background-color: #1f2937;
    color: #fff;
    position: relative; /* 图片绝对定位的参考容器 */
    overflow: hidden; /* 防止图片超出（可选，不影响显示） */
    /* 去掉flex布局（绝对定位图片不需要），改用文字居中 */
    display: flex;
    align-items: center;
    justify-content: center;
}

/* 文字：置顶/居中显示，层级高于图片 */
.descr {
    font-size: 24px;
    text-align: center;
    position: relative; /* 必须加，才能生效z-index */
    z-index: 2; /* 确保文字在图片上方 */
    padding: 0 20px; /* 防止文字贴边 */
}

/* 图片：绝对定位铺满左侧，不遮挡文字 */
.illustration {
    position: absolute; /* 脱离文档流，铺满父容器 */
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    object-fit: cover; /* 铺满容器，裁剪边缘（无空隙） */
    /* 可选：图片加轻微透明度，让文字更清晰 */
    opacity: 0.9;
}

/* 右侧区域：保持原有样式 */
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

.welcome-title {
    font-size: 26px;
    font-weight: bold;
    margin-bottom: 20px;
    color: #1e293b;
}

.login-type-wrapper {
    display: flex;
    align-items: center;
    margin-bottom: 20px;
    width: 200px;
}

.login-type-wrapper::before,
.login-type-wrapper::after {
    content: '';
    flex: 1;
    height: 1px;
    background-color: #e2e8f0;
}

.login-type-wrapper::before {
    margin-right: 10px;
}

.login-type-wrapper::after {
    margin-left: 10px;
}

.login-type {
    font-size: 13px;
    color: #64748b;
    white-space: nowrap;
}

.login-form {
    width: 350px;
}

.login-btn {
    width: 100%;
    height: 40px;
    font-size: 14px;
}

.links {
    display: flex;
    justify-content: right;
    margin: 20px 0;
    font-size: 14px;
    color: #409eff;
}

.links a {
    text-decoration: none;
    color: #409eff;
}

.links a:hover {
    text-decoration: underline;
}
</style>