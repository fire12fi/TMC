<template>
    <div style="margin: 10px;">
        <el-card>
            <div style="margin-bottom: 10px">
                <el-input style="width: 200px; margin: 0 5px" placeholder="查询订单号" v-model="orderNo"></el-input>
                <el-button type="success" plain @click="load(1)">查询</el-button>
                <el-button type="info" plain @click="reset">重置</el-button>
            </div>
            <el-table :data="tableData" stripe>
                <el-table-column prop="orderNo" label="订单号" width="150"></el-table-column>
                <el-table-column prop="goodsName" label="商品名称" :show-overflow-tooltip="true" width="200"></el-table-column>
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
                <el-table-column prop="userName" label="申请人" width="100">
                    <template v-slot="scope">
                        {{ scope.row.user?.name || '未知' }}
                    </template>
                </el-table-column>
                <el-table-column prop="createTime" label="申请时间" width="150"></el-table-column>
                <el-table-column label="操作" align="center" width="200">
                    <template v-slot="scope">
                        <template v-if="scope.row.status === 'PENDING'">
                            <el-button size="mini" type="success" plain @click="approve(scope.row)">通过</el-button>
                            <el-button size="mini" type="danger" plain @click="showRejectDialog(scope.row)">拒绝</el-button>
                        </template>
                        <template v-else>
                            <span style="color:#999">已处理</span>
                        </template>
                    </template>
                </el-table-column>
            </el-table>

            <div style="margin: 10px 0">
                <el-pagination
                    background
                    @size-change="handleSizeChange"
                    @current-change="handleCurrentChange"
                    :current-page="pageNum"
                    :page-sizes="[2, 5, 10, 20]"
                    :page-size="pageSize"
                    layout="total, prev, pager, next"
                    :total="total">
                </el-pagination>
            </div>
        </el-card>

        <el-dialog
            title="拒绝退货"
            :visible.sync="rejectDialog"
            width="400px"
            :close-on-click-modal="false"
            :close-on-press-escape="false"
        >
            <el-form :model="rejectForm" label-width="80px">
                <el-form-item label="拒绝原因" required>
                    <el-input
                        v-model="rejectForm.rejectReason"
                        type="textarea"
                        rows="3"
                        placeholder="请输入拒绝原因"
                    ></el-input>
                </el-form-item>
            </el-form>
            <template v-slot:footer>
                <el-button @click="rejectDialog = false">取消</el-button>
                <el-button type="danger" @click="submitReject">确认拒绝</el-button>
            </template>
        </el-dialog>
    </div>
</template>

<script>
export default {
    name: "RefundManager",
    data() {
        return {
            tableData: [],
            pageNum: 1,
            pageSize: 10,
            orderNo: '',
            total: 0,
            rejectDialog: false,
            rejectForm: {
                id: '',
                rejectReason: ''
            }
        }
    },
    created() {
        this.load()
    },
    methods: {
        load(pageNum) {
            if (pageNum) this.pageNum = pageNum
            this.$request.get('/refund/admin/page', {
                params: {
                    pageNum: this.pageNum,
                    pageSize: this.pageSize,
                    orderNo: this.orderNo
                }
            }).then(res => {
                if (res.code === '200') {
                    this.tableData = res.data?.records
                    this.total = res.data?.total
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
        },
        approve(row) {
            this.$confirm('确认通过该退货申请？', '确认', { type: "warning" }).then(() => {
                this.$request.post('/refund/audit', {
                    id: row.id,
                    status: 'APPROVED',
                    auditorId: JSON.parse(localStorage.getItem('user')).id
                }).then(res => {
                    if (res.code === '200') {
                        this.$notify.success({ message: res.msg });
                        this.load();
                    } else {
                        this.$notify.error({ message: res.msg });
                    }
                })
            }).catch(() => {})
        },
        showRejectDialog(row) {
            this.rejectForm = {
                id: row.id,
                rejectReason: ''
            }
            this.rejectDialog = true;
        },
        submitReject() {
            if (!this.rejectForm.rejectReason.trim()) {
                this.$notify.error({ message: '请输入拒绝原因' });
                return;
            }
            this.$request.post('/refund/audit', {
                id: this.rejectForm.id,
                status: 'REJECTED',
                rejectReason: this.rejectForm.rejectReason,
                auditorId: JSON.parse(localStorage.getItem('user')).id
            }).then(res => {
                if (res.code === '200') {
                    this.$notify.success({ message: res.msg });
                    this.rejectDialog = false;
                    this.load();
                } else {
                    this.$notify.error({ message: res.msg });
                }
            })
        },
        reset() {
            this.orderNo = ''
            this.load()
        },
        handleCurrentChange(pageNum) {
            this.pageNum = pageNum
            this.load()
        },
        handleSizeChange(pageSize) {
            this.pageSize = pageSize
            this.load()
        }
    }
}
</script>

<style scoped>
</style>