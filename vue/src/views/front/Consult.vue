<template>
    <div class="consult-container">
        <div class="title">在线问诊 / 处方咨询</div>

        <el-card class="consult-card" shadow="hover">
            <div class="form-item">
                <label class="form-label">咨询内容：</label>
                <el-input
                    v-model="form.content"
                    type="textarea"
                    :rows="5"
                    placeholder="请详细描述你的病情..."
                    resize="none"
                />
            </div>

            <div class="form-item">
                <label class="form-label">上传处方（可选）：</label>
                <el-upload
                    :auto-upload="false"
                    :file-list="fileList"
                    :on-change="handleChange"
                    accept="image/*"
                    list-type="picture-card"
                    :limit="1"
                >
                    <i class="el-icon-plus"></i>
                </el-upload>
            </div>

            <div class="submit-btn">
                <el-button type="primary" size="large" @click="submitConsult">提交咨询</el-button>
            </div>
        </el-card>

        <div class="history-section">
            <div class="history-title">我的咨询记录</div>
            <div v-if="loading" class="loading">加载中...</div>
            <div v-else-if="historyList.length === 0" class="empty-tip">暂无咨询记录</div>
            <div v-else class="history-list">
                <div class="item" v-for="item in historyList" :key="item.id">
                    <div class="question-box">
                        <div class="user-info">
                            患者：{{ item.userName }}
                            <span class="time">{{ item.createTime }}</span>
                        </div>
                        <div class="content">问题：{{ item.content }}</div>
                        <div v-if="item.img" class="img-box">
                            <img :src="item.img" style="width:150px;border-radius:6px">
                        </div>

                        <!-- 👇 用户端删除按钮 -->
                        <el-button
                            type="danger"
                            size="mini"
                            style="margin-top:10px"
                            @click="deleteMyConsult(item)"
                        >
                            删除这条咨询
                        </el-button>
                    </div>

                    <div class="answer-box" v-if="item.reply">
                        <div class="pharmacist-info">药师回复</div>
                        <div class="reply-content">{{ item.reply }}</div>
                    </div>

                    <div class="wait-box" v-else>药师正在处理中...</div>
                </div>
            </div>
        </div>
    </div>
</template>

<script>
export default {
    name: "Consult",
    data() {
        return {
            user: JSON.parse(localStorage.getItem("user") || "{}"),
            form: {
                content: "",
                img: ""
            },
            fileList: [],
            historyList: [],
            loading: false
        };
    },
    mounted() {
        this.getConsultList();
        // 如果是从商品详情页跳转过来的，自动带入药品名称
        if (this.$route.query.goodsName) {
            this.form.content = `咨询药品：${this.$route.query.goodsName}\n`;
        }
    },
    methods: {
        handleChange(file) {
            this.fileList = [file];
            // 转 Base64 永久保存
            let reader = new FileReader();
            reader.readAsDataURL(file.raw);
            reader.onload = () => {
                this.form.img = reader.result; // Base64 字符串，永久有效
            };
        },

        submitConsult() {
            if (!this.form.content) {
                this.$message.warning("请输入咨询内容");
                return;
            }

            const data = {
                content: this.form.content,
                img: this.form.img,
                userId: this.user.id,
                userName: this.user.name
            };

            // 如果是从商品详情页跳转的，带入 goodsId
            if (this.$route.query.goodsId) {
                data.goodsId = this.$route.query.goodsId;
            }

            this.$request.post("/consult/add", data).then(res => {
                if (res.code === 200) {
                    this.$message.success("提交成功！");
                    this.form = { content: "", img: "" };
                    this.fileList = [];
                    this.getConsultList();
                } else {
                    this.$message.error("提交失败");
                }
            }).catch(() => {
                this.$message.error("网络异常，请重试");
            });
        },

        getConsultList() {
            this.loading = true;
            this.$request.get("/consult/myList", {
                params: { userId: this.user.id }
            }).then(res => {
                this.loading = false;
                if (res.code === 200) {
                    this.historyList = res.data;
                }
            }).catch(() => {
                this.loading = false;
            });
        },

        // ==================== ✅ 新增：用户删除自己的咨询 ====================
        deleteMyConsult(item) {
            this.$confirm('确定要删除这条咨询记录吗？', '提示', {
                type: 'warning'
            }).then(() => {
                // 🔥 和你后端接口完全一致：POST /consult/delete?id=xxx
                this.$request.post('/consult/delete?id=' + item.id).then(res => {
                    if (res.code === "200") {
                        this.$message.success('删除成功');
                        this.getConsultList();
                    } else {
                        this.$message.error('删除失败');
                    }
                });
            }).catch(() => {});
        }
    }
};
</script>

<style scoped>
.consult-container {
    max-width: 1000px;
    margin: 30px auto;
    padding: 0 20px;
}
.title {
    font-size: 22px;
    font-weight: 600;
    margin-bottom: 20px;
    padding-left: 6px;
    border-left: 4px solid #409EFF;
}
.consult-card {
    margin-bottom: 30px;
    padding: 20px;
}
.form-item {
    margin-bottom: 20px;
}
.form-label {
    margin-bottom: 8px;
    font-weight: 500;
    display: block;
}
.submit-btn {
    text-align: center;
}
.history-section {
    margin-top: 20px;
}
.history-title {
    font-size: 18px;
    font-weight: 600;
    margin-bottom: 15px;
}
.loading {
    text-align: center;
    padding: 30px;
    color: #666;
}
.empty-tip {
    text-align: center;
    padding: 40px;
    color: #999;
}
.item {
    border: 1px solid #eee;
    border-radius: 8px;
    margin-bottom: 15px;
    overflow: hidden;
}
.question-box {
    background: #f7f8fa;
    padding: 15px;
}
.user-info {
    font-weight: 500;
    margin-bottom: 5px;
    display: flex;
    justify-content: space-between;
}
.time {
    color: #999;
    font-weight: 400;
    font-size: 12px;
}
.content {
    margin-bottom: 10px;
}
.img-box {
    margin-top: 5px;
}
.answer-box {
    background: #e6f7ff;
    padding: 15px;
    border-top: 1px solid #e6e6e6;
}
.pharmacist-info {
    font-weight: 500;
    color: #009944;
    margin-bottom: 5px;
}
.reply-content {
    line-height: 1.6;
}
.wait-box {
    background: #fafafa;
    padding: 15px;
    color: #999;
    text-align: center;
}
</style>