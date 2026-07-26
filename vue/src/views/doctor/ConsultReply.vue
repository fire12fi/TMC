<template>
    <div class="doctor-container">
        <div class="header">
            <h2>患者咨询管理</h2>
        </div>

        <div v-if="loading" class="loading-box">
            <i class="el-icon-loading"></i>
            <span>加载中...</span>
        </div>

        <div v-else-if="list.length === 0" class="empty-box">
            <i class="el-icon-document"></i>
            <p>暂无患者咨询记录</p>
        </div>

        <div v-else class="consult-list">
            <div class="consult-item" v-for="item in list" :key="item.id">
                <div class="question-section">
                    <div class="user-info">
                        <span class="user-name">患者：{{ item.userName }}</span>
                        <span class="create-time">{{ item.createTime }}</span>
                    </div>
                    <div class="question-content">
                        <p><strong>咨询内容：</strong>{{ item.content }}</p>
                    </div>

                    <div v-if="item.img" class="img-box">
                        <span class="img-label">处方图片：</span>
                        <el-image
                            :src="item.img"
                            fit="cover"
                            :preview-src-list="[item.img]"
                            style="width: 180px; height: 180px; border-radius: 6px"
                        />
                    </div>
                </div>

                <div class="reply-section">
                    <div v-if="!item.reply" class="reply-input">
                        <el-input
                            v-model="item.replyContent"
                            type="textarea"
                            :rows="3"
                            placeholder="请输入对患者的回复/用药建议..."
                            resize="none"
                        />
                        <div style="display: flex; gap: 10px; margin-top: 10px">
                            <el-button
                                type="primary"
                                size="small"
                                @click="submitReply(item)"
                            >
                                提交回复
                            </el-button>

                            <!-- 👇 新增：删除按钮 -->
                            <el-button
                                type="danger"
                                size="small"
                                @click="deleteConsult(item)"
                            >
                                删除记录
                            </el-button>
                        </div>
                    </div>

                    <div v-else class="reply-show">
                        <div class="reply-title">药师回复：</div>
                        <div class="reply-text">{{ item.reply }}</div>

                        <!-- 👇 已回复也可以删除 -->
                        <el-button
                            type="danger"
                            size="small"
                            style="margin-top: 10px"
                            @click="deleteConsult(item)"
                        >
                            删除记录
                        </el-button>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script>
export default {
    name: "ConsultReply",
    data() {
        return {
            list: [],
            loading: false
        };
    },
    mounted() {
        this.getConsultList();
    },
    methods: {
        getConsultList() {
            this.loading = true;
            this.$request.get("/consult/allList")
                .then(res => {
                    this.loading = false;
                    if (res.code === 200) {
                        this.list = res.data.map(item => {
                            item.replyContent = "";
                            return item;
                        });
                    } else {
                        this.$message.error(res.msg || "获取失败");
                    }
                })
                .catch(() => {
                    this.loading = false;
                    this.$message.error("网络异常");
                });
        },

        submitReply(item) {
            if (!item.replyContent?.trim()) {
                this.$message.warning("请输入回复内容");
                return;
            }

            this.$request.post("/consult/reply", {
                id: item.id,
                reply: item.replyContent
            }).then(res => {
                if (res.code === 200) {
                    this.$message.success("回复成功");
                    item.reply = item.replyContent;
                    item.replyContent = "";
                } else {
                    this.$message.error("回复失败");
                }
            }).catch(() => {
                this.$message.error("网络异常");
            });
        },
        deleteConsult(item) {
            this.$confirm('确定要删除这条咨询记录吗？', '确认删除', {
                type: "warning"
            }).then(() => {
                // 用 POST，不是 DELETE！！！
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
.doctor-container {
    max-width: 100%;
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
    padding: 20px;
}
.header {
    margin-bottom: 24px;
    padding-bottom: 12px;
    border-bottom: 2px solid #409eff;
}
.header h2 {
    margin: 0;
    font-size: 20px;
    color: #303133;
}
.loading-box {
    text-align: center;
    padding: 60px 0;
    color: #606266;
    font-size: 16px;
}
.loading-box i {
    margin-right: 8px;
    font-size: 20px;
}
.empty-box {
    text-align: center;
    padding: 60px 0;
    color: #909399;
}
.empty-box i {
    font-size: 48px;
    margin-bottom: 16px;
}
.consult-list {
    display: flex;
    flex-direction: column;
    gap: 20px;
}
.consult-item {
    border: 1px solid #e4e7ed;
    border-radius: 8px;
    overflow: hidden;
}
.question-section {
    background: #f5f7fa;
    padding: 20px;
}
.user-info {
    display: flex;
    justify-content: space-between;
    margin-bottom: 12px;
}
.user-name {
    font-weight: 600;
    color: #409eff;
}
.create-time {
    color: #909399;
    font-size: 12px;
}
.img-box {
    margin-top: 12px;
}
.reply-section {
    padding: 20px;
    background: #fff;
    border-top: 1px solid #e4e7ed;
}
.reply-show .reply-title {
    font-weight: 600;
    color: #009944;
    margin-bottom: 8px;
}
</style>