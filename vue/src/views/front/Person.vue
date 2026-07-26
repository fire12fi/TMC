<template>
  <div class="form-container">
    <el-card class="form-card">
      <div class="card-header">个人信息</div>

      <el-form :model="user" label-width="80px" class="user-form">
        <div class="avatar-section">
          <el-upload
              class="avatar-uploader"
              action="http://localhost:9999/file/upload"
              :headers="{ token: user.token }"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
          >
            <img v-if="user.avatar" :src="user.avatar" class="avatar" />
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
        </div>

        <el-form-item label="用户名" prop="username">
          <el-input v-model="user.username" placeholder="用户名" disabled />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="user.name" placeholder="姓名" />
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="user.phone" placeholder="电话" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="user.email" placeholder="邮箱" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input type="textarea" v-model="user.address" placeholder="地址" />
        </el-form-item>
        <el-form-item label="性别" prop="sex">
          <el-radio v-model="user.sex" label="男">男</el-radio>
          <el-radio v-model="user.sex" label="女">女</el-radio>
        </el-form-item>
        <el-form-item label="年龄" prop="age">
          <el-input v-model="user.age" placeholder="年龄" />
        </el-form-item>
        <el-form-item label="个人介绍" prop="infos">
          <el-input type="textarea" v-model="user.infos" placeholder="个人介绍" />
        </el-form-item>
        <div class="form-actions">
          <el-button type="primary" @click="update">保 存</el-button>
          <el-button type="success" @click="$router.push('/front/password')">修改密码</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script>
export default {
  name: "Person",
  data() {
    return {
      user: JSON.parse(localStorage.getItem('user') || '{}'),
      dialogFormVisible: false,
      form: {
        account: 0,
        type: '微信支付'
      }
    }
  },
  methods: {
    update() {
      this.$request.put('/user/update', this.user).then(res => {
        if (res.code === '200') {
          this.$message.success('保存成功')
          localStorage.setItem('user', JSON.stringify(this.user))
          this.$emit('update:user', this.user)
        } else {
          this.$notify.error({title: '成功', message: res.msg, showClose: false, duration: 2000});
        }
      })
    },
    handleAvatarSuccess(response) {
      this.user.avatar = response.data
    },
  }
}
</script>

<style scoped>
.form-container {
  display: flex;
  justify-content: center;
  padding: 10px;
  box-sizing: border-box;
}

.form-card {
  width: 30%;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border-radius: 12px;
  transition: box-shadow 0.3s ease;
}

.card-header {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
  background-color: #fff;
}

.form-card:hover {
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.user-form {
  padding: 20px 30px;
}

.avatar-section {
  text-align: center;
  margin: 20px 0;
}

:deep(.el-form-item__label) {
  font-weight: bold;
  color: #333;
}

:deep(.avatar-uploader .el-upload) {
  border: 1px dashed #d9d9d9;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  border-radius: 50%;
  width: 78px;
  height: 78px;
  display: inline-block;
  line-height: 178px;
  text-align: center;
  transition: border-color 0.3s;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  line-height: 178px;
  text-align: center;
  border-radius: 50%;
  background-color: #f8f8f8;
}

/* 已上传头像样式 */
.avatar {
  width: 78px;                             /* 固定宽度 */
  height: 78px;                            /* 固定高度 */
  display: block;                           /* 块级元素 */
  border-radius: 50%;                       /* 圆形 */
  object-fit: cover;                        /* 裁剪填充 */
  transition: transform 0.3s ease;          /* 缩放过渡 */
}

/* 头像悬停轻微放大 */
.avatar:hover {
  transform: scale(1.05);                   /* 放大5% */
}

/* 操作按钮组：居中 + 间距 */
.form-actions {
  text-align: center;                       /* 按钮居中 */
  margin-top: 30px;                         /* 与表单间距 */
}

.form-actions .el-button {
  margin: 0 10px;                           /* 按钮左右间距 */
  min-width: 100px;                         /* 最小宽度 */
}

/* 自定义充值按钮样式 */
.custom-recharge-btn {
  background-color: #edbf37 !important;     /* 基础背景色 */
  border-color: #edbf37 !important;         /* 去掉默认边框 */
}

/* 悬停状态样式 */
.custom-recharge-btn:hover {
  background-color: #f4d782 !important;      /* 基础背景色 */
  border-color: #edbf37 !important;          /* 去掉默认边框 */
}
</style>
