<template>
    <div>
        <el-card>
            <div style="margin-bottom: 10px">
                <el-input style="width: 200px; margin: 0 5px" placeholder="查询商品名称" v-model="name"></el-input>
                <el-input style="width: 200px; margin: 0 5px" placeholder="查询订单号" v-model="orderNo"></el-input>
                <el-button type="success" plain @click="load(1)">查询</el-button>
                <el-button type="info" plain @click="reset">重置</el-button>
            </div>

            <!-- 表格 -->
            <el-table :data="tableData" stripe border>
                <el-table-column label="商品名称" width="200">
                    <template v-slot="scope">
                        <el-link :href="'/front/goodsDetail?id=' + scope.row.goodsId" :underline="false">{{ scope.row.name }}</el-link>
                    </template>
                </el-table-column>
                <el-table-column prop="orderNo" label="订单号" width="180"></el-table-column>
                <el-table-column prop="price" label="总价" width="80"></el-table-column>
                <el-table-column prop="nums" label="数量" width="80"></el-table-column>
                <el-table-column prop="userName" label="姓名" width="100"></el-table-column>
                <el-table-column prop="userPhone" label="电话" width="150"></el-table-column>
                <el-table-column prop="userAddress" label="地址" width="200"></el-table-column>
                <el-table-column prop="time" label="购买时间" width="180"></el-table-column>
                <el-table-column label="支付状态" width="100">
                    <template v-slot="scope">
                        <el-tag :type="scope.row.payState === 1 ? 'success' : 'danger'">
                            {{ scope.row.payState === 1 ? '已支付' : '未支付' }}
                        </el-tag>
                    </template>
                </el-table-column>

                <el-table-column label="操作" align="center" width="200">
                    <template v-slot="scope">
                        <el-button size="mini" type="success" plain @click="detail(scope.row)">详情</el-button>
                        <el-button size="mini" type="danger" plain @click="del(scope.row.id)">删除</el-button>
                    </template>
                </el-table-column>
            </el-table>

            <div style="margin:10px 0">
                <el-pagination
                    background
                    @size-change="handleSizeChange"
                    @current-change="handleCurrentChange"
                    :current-page="pageNum"
                    :page-sizes="[5,10,20]"
                    :page-size="pageSize"
                    layout="total,prev,pager,next"
                    :total="total"
                ></el-pagination>
            </div>
        </el-card>

        <!-- 详情抽屉 -->
        <el-drawer :visible.sync="formDetailVisible" title="订单详情" size="50%">
            <el-form label-width="100px" :model="form">
                <el-form-item label="商品名称">{{ form.name }}</el-form-item>
                <el-form-item label="订单号">{{ form.orderNo }}</el-form-item>
                <el-form-item label="总价">{{ form.price }}</el-form-item>
                <el-form-item label="数量">{{ form.nums }}</el-form-item>
                <el-form-item label="姓名">{{ form.userName }}</el-form-item>
                <el-form-item label="电话">{{ form.userPhone }}</el-form-item>
                <el-form-item label="地址">{{ form.userAddress }}</el-form-item>
                <el-form-item label="时间">{{ form.time }}</el-form-item>
                <el-form-item label="支付状态">
                    <div>{{ form.payState === 1 ? '已支付' : '未支付' }}</div>
                </el-form-item>
            </el-form>
        </el-drawer>
    </div>
</template>

<script>
export default {
    name: "OrderList",
    data() {
        return {
            tableData: [],
            pageNum: 1,
            pageSize: 10,
            name: "",
            orderNo: "",
            total: 0,
            formDetailVisible: false,
            form: {},
        };
    },
    created() {
        this.load();
    },
    methods: {
        load(pageNum) {
            if (pageNum) this.pageNum = pageNum;

            // 核心改动1：调用新的搜索接口，传递搜索参数
            this.$request.get("/orders/adminSearch", {
                params: { // URL参数拼接（对应后端@RequestParam）
                    name: this.name,
                    orderNo: this.orderNo
                }
            }).then(res => {
                console.log("后端返回的搜索数据：", res.data);

                let all = res.data || [];
                this.total = all.length;

                // 前端分页逻辑保留（如果后端未做分页）
                let start = (this.pageNum - 1) * this.pageSize;
                let end = start + this.pageSize;
                this.tableData = all.slice(start, end);
            }).catch(err => {
                // 新增：接口异常处理
                console.error("搜索接口调用失败：", err);
                this.$notify.error("数据加载失败，请稍后重试");
                this.tableData = [];
                this.total = 0;
            });
        },

        detail(row) {
            this.form = { ...row };
            this.formDetailVisible = true;
        },

        del(id) {
            this.$confirm("确定删除？", "提示", { type: "warning" })
                .then(() => {
                    this.$request.delete("/orders/delete?id=" + id)
                        .then(res => {
                            if (res.code === "200") {
                                this.$notify.success("删除成功");
                                this.load(1); // 删除后重新加载搜索结果
                            } else {
                                this.$notify.error(res.msg || "删除失败");
                            }
                        })
                        .catch(err => {
                            console.error("删除异常：", err);
                            this.$notify.error("删除失败，请稍后重试");
                        });
                })
                .catch(() => {
                    this.$notify.info("已取消删除");
                });
        },

        reset() {
            // 核心改动2：重置搜索条件后重新加载
            this.name = "";
            this.orderNo = "";
            this.load(1); // 重置后回到第一页
        },

        handleCurrentChange(val) {
            this.pageNum = val;
            this.load(); // 分页切换时携带当前搜索条件
        },

        handleSizeChange(val) {
            this.pageSize = val;
            this.load(); // 每页条数切换时携带当前搜索条件
        },
    },
};
</script>

<style scoped>
</style>