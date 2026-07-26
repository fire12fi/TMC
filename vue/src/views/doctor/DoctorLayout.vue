<template>
    <div class="manager-container">
        <!-- 顶部栏：和后台一模一样的样式 -->
        <div class="manager-header">
            <div class="manager-header-left clickable" @click="$router.push('/doctor/consultreply')">
                <img src="@/assets/logo.svg" />
                <div class="title">药师工作台</div>
            </div>

            <div class="manager-header-center">
                <el-breadcrumb separator-class="el-icon-arrow-right">
                    <el-breadcrumb-item>首页</el-breadcrumb-item>
                    <el-breadcrumb-item>{{ $route.meta.name }}</el-breadcrumb-item>
                </el-breadcrumb>
            </div>

            <!-- 头像 + 个人信息下拉 -->
            <div class="manager-header-right">
                <el-dropdown placement="bottom">
                    <div class="avatar">
                        <img :src="user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
                        <div style="cursor: pointer;font-weight: bold">{{ user.name || '药师' }}</div>
                    </div>
                    <el-dropdown-menu slot="dropdown">
                        <el-dropdown-item @click.native="$router.push('/doctor/person')">个人信息</el-dropdown-item>
                        <el-dropdown-item @click.native="logout">退出登录</el-dropdown-item>
                    </el-dropdown-menu>
                </el-dropdown>
            </div>
        </div>

        <!-- 主体布局：左侧菜单 + 右侧内容 -->
        <div class="manager-main">
            <!-- 左侧边栏 -->
            <div class="manager-main-left">
                <el-menu router style="border: none" :default-active="$route.path">
                    <el-menu-item index="/doctor/home">
                        <i class="el-icon-s-home"></i>
                        <span slot="title">工作台</span>
                    </el-menu-item>
                    <el-menu-item index="/doctor/consultreply">
                        <i class="el-icon-chat-dot-round"></i>
                        <span slot="title">处方审核与回复</span>
                    </el-menu-item>
                    <el-menu-item index="/doctor/person">
                        <i class="el-icon-user"></i>
                        <span slot="title">个人信息</span>
                    </el-menu-item>
                </el-menu>
            </div>

            <!-- 右侧内容：子页面渲染在这里 -->
            <div class="manager-main-right">
                <router-view />
            </div>
        </div>
    </div>
</template>

<script>
export default {
    name: "DoctorLayout",
    data() {
        return {
            user: JSON.parse(localStorage.getItem("user") || "{}"),
        };
    },
    methods: {
        logout() {
            localStorage.removeItem("user");
            this.$router.push("/login");
        }
    }
};
</script>

<style>
@import "@/assets/css/manager.css";
</style>