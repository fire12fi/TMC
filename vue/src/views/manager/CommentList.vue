<template>
    <div style="margin: 10px auto; width: 70%; min-height: 90vh">
        <el-card>
            <div style="margin-bottom: 10px">
                <!-- 新增商品ID搜索框 -->
                <el-input
                    style="width: 200px; margin: 0 5px"
                    placeholder="搜索商品ID"
                    v-model="goodsId"
                    clearable
                    type="number"
                ></el-input>
                <el-input
                    style="width: 250px; margin: 0 5px"
                    placeholder="搜索评价内容"
                    v-model="content"
                    clearable
                ></el-input>
                <el-button type="primary" plain @click="load">搜索</el-button>
                <el-button type="info" plain @click="reset">重置</el-button>
            </div>

            <el-table :data="tableData" stripe border>
                <el-table-column label="ID" prop="id" width="100"></el-table-column>
                <el-table-column label="商品ID" prop="goodsId" width="100"></el-table-column>
                <el-table-column label="订单ID" prop="orderId" width="100"></el-table-column>
                <el-table-column label="用户ID" prop="userId" width="100"></el-table-column>

                <el-table-column label="评分" width="100">
                    <template v-slot="scope">
                        <el-rate v-model="scope.row.score" disabled></el-rate>
                    </template>
                </el-table-column>

                <el-table-column label="评价内容" min-width="300" prop="content"></el-table-column>
                <el-table-column label="评价时间" prop="createTime" width="180"></el-table-column>

                <el-table-column label="操作" align="center" width="120">
                    <template v-slot="scope">
                        <el-button
                            type="danger"
                            size="mini"
                            plain
                            @click="del(scope.row.id)"
                        >删除</el-button>
                    </template>
                </el-table-column>
            </el-table>

            <!-- 分页：显示第几页/共几页 + 10条/页 -->
            <div style="margin:10px 0; display: flex; align-items: center; justify-content: space-between;">
                <div>
                    第 {{ pageNum }} 页 / 共 {{ totalPage }} 页
                </div>
                <el-pagination
                    background
                    @current-change="handleCurrentChange"
                    :current-page="pageNum"
                    :page-size="pageSize"
                    layout="total,prev,pager,next"
                    :total="total"
                ></el-pagination>
            </div>
        </el-card>
    </div>
</template>

<script>
export default {
    name: "CommentList",
    data() {
        return {
            tableData: [],
            pageNum: 1,
            pageSize: 10, // 固定10条/页
            total: 0,
            totalPage: 1, // 总页数
            content: "",
            goodsId: "" // 新增商品ID搜索参数
        };
    },
    created() {
        this.load();
    },
    methods: {
        load() {
            // 1. 无商品ID时：查全部评价（兼容原有逻辑）；有商品ID时：调用/list接口查指定商品评价
            const requestParams = {};
            let requestUrl = "/comments/all";

            if (this.goodsId) {
                requestUrl = "/comments/list";
                requestParams.params = { goodsId: Number(this.goodsId) };
            } else {
                requestParams.params = { content: this.content };
            }

            this.$request.get(requestUrl, requestParams).then(res => {
                let allData = res.data || [];

                // 2. 若有评价内容搜索关键词，二次过滤（兼容原有内容搜索）
                if (this.content && !this.goodsId) {
                    allData = allData.filter(item =>
                        item.content && item.content.includes(this.content)
                    );
                }

                this.total = allData.length;
                // 计算总页数
                this.totalPage = Math.ceil(this.total / this.pageSize) || 1;
                // 前端分页：截取当前页数据
                let start = (this.pageNum - 1) * this.pageSize;
                let end = start + this.pageSize;
                this.tableData = allData.slice(start, end);
            });
        },

        del(id) {
            this.$confirm("确定要删除这条评价吗？", "提示", { type: "warning" })
                .then(() => {
                    this.$request.delete("/comments/delete", { params: { id } })
                        .then(res => {
                            if (res.code === "200") {
                                this.$notify.success("删除成功");
                                this.load();
                            }
                        });
                })
                .catch(() => {
                    this.$notify.info("已取消删除");
                });
        },

        handleCurrentChange(val) {
            this.pageNum = val;
            this.load();
        },

        // 新增重置功能（参考分类管理）
        reset() {
            this.goodsId = "";
            this.content = "";
            this.pageNum = 1;
            this.load();
        }
    }
};
</script>

<style scoped>
</style>