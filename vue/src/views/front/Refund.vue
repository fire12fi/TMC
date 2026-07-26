<template>
    <div style="margin: 10px auto;width: 70%;min-height: 90vh">
        <el-card>
            <h3 style="margin-bottom: 15px;">我的退货记录</h3>
            <el-table :data="tableData" stripe>
                <el-table-column prop="orderNo" label="订单号" width="150"></el-table-column>
                <el-table-column prop="goodsName" label="商品名称" :show-overflow-tooltip="true" width="200">
                    <template v-slot="scope">
                        <el-link :href="'/front/goodsDetail?id=' + scope.row.goodsId" :underline="false">{{scope.row.goodsName}}</el-link>
                    </template>
                </el-table-column>
                <el-table-column prop="price" label="金额" width="80"></el-table-column>
                <el-table-column prop="nums" label="数量" width="60"></el-table-column>
                <el-table-column prop="reason" label="退货原因" width="120"></el-table-column>
                <el-table-column prop="detail" label="详细说明" width="200" :show-overflow-tooltip="true"></el-table-column>
                <el-table-column prop="status" label="状态" width="100">
                    <template v-slot="scope">
                        <el-tag :type="getStatusType(scope.row.status)">
                            {{ getStatusText(scope.row.status) }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="rejectReason" label="拒绝原因" width="200" :show-overflow-tooltip="true"></el-table-column>
                <el-table-column prop="createTime" label="申请时间" width="150"></el-table-column>
            </el-table>

            <div v-if="tableData.length === 0" style="text-align: center; padding: 50px;">
                暂无退货记录
            </div>
        </el-card>
    </div>
</template>

<script>
export default {
    name: "Refund",
    data() {
        return {
            tableData: []
        }
    },
    created() {
        this.load()
    },
    methods: {
        load() {
            this.$request.get('/refund/my').then(res => {
                if (res.code === '200') {
                    this.tableData = res.data;
                }
            })
        },
        getStatusType(status) {
            switch (status) {
                case 'PENDING': return 'warning';
                case 'APPROVED': return 'success';
                case 'REJECTED': return 'danger';
                default: return 'info';
            }
        },
        getStatusText(status) {
            switch (status) {
                case 'PENDING': return '待审核';
                case 'APPROVED': return '已通过';
                case 'REJECTED': return '已拒绝';
                default: return status;
            }
        }
    }
}
</script>

<style scoped>
</style>