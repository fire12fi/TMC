<template>
    <div style="margin: 10px auto;width: 70%;min-height: 90vh">
        <el-card>
            <div style="margin-bottom: 10px">
                <el-input style="width: 200px; margin: 0 5px" placeholder="查询商品名称" v-model="name"></el-input>
                <el-input style="width: 200px; margin: 0 5px" placeholder="查询订单号" v-model="orderNo"></el-input>
                <el-button type="success" plain @click="load(1)">查询</el-button>
                <el-button type="info" plain @click="reset">重置</el-button>
            </div>
            <el-table :data="tableData" stripe>
                <el-table-column prop="name" label="商品名称" :show-overflow-tooltip="true" width="200">
                    <template v-slot="scope">
                        <el-link :href="'/front/goodsDetail?id=' + scope.row.goodsId" :underline="false">{{scope.row.name}}</el-link>
                    </template>
                </el-table-column>
                <el-table-column prop="name" label="商品封面" :show-overflow-tooltip="true">
                    <template v-slot="scope">
                        <el-image v-if="scope.row.goods && scope.row.goods.cover" style="width: 50px; height: 50px" :src="scope.row.goods.cover" fit="cover" :preview-src-list="[scope.row.goods.cover]"></el-image>
                    </template>
                </el-table-column>
                <el-table-column prop="orderNo" label="订单号" width="150"></el-table-column>
                <el-table-column prop="price" label="总价" width="50"></el-table-column>
                <el-table-column prop="nums" label="数量" width="50"></el-table-column>
                <el-table-column prop="userName" label="姓名"></el-table-column>
                <el-table-column prop="userPhone" label="联系方式"></el-table-column>
                <el-table-column prop="userAddress" label="地址"></el-table-column>
                <el-table-column prop="time" label="购买时间"></el-table-column>

                <!-- 订单状态：以后端 state 为准，并展示待支付倒计时 -->
                <el-table-column label="订单状态" width="150">
                    <template v-slot="scope">
                        <el-tag :type="getOrderStateTagType(scope.row)">
                            {{ getOrderStateText(scope.row) }}
                        </el-tag>
                        <div v-if="isPendingPay(scope.row)" class="countdown-text">
                            剩余 {{ getOrderCountdown(scope.row) }}
                        </div>
                    </template>
                </el-table-column>

                <!-- 退货状态 -->
                <el-table-column label="退货状态" width="150">
                    <template v-slot="scope">
                        <template v-if="scope.row.refundStatus === 'APPROVED'">
                            <el-tag type="success">退货已通过</el-tag>
                        </template>
                        <template v-else-if="scope.row.refundStatus === 'REJECTED'">
                            <el-tag type="danger">退货失败</el-tag>
                        </template>
                        <template v-else-if="scope.row.refundStatus === 'PENDING'">
                            <el-tag type="warning">退货审核中</el-tag>
                        </template>
                        <template v-else-if="scope.row.refundStatus === 'REFUNDED'">
                            <el-tag type="info">已退款</el-tag>
                        </template>
                        <template v-else>
                            <span style="color:#999">暂无退货</span>
                        </template>
                    </template>
                </el-table-column>

                <!-- 退货原因/拒绝原因 -->
                <el-table-column label="退货信息" width="200" :show-overflow-tooltip="true">
                    <template v-slot="scope">
                        <template v-if="scope.row.refundStatus === 'REJECTED'">
                            <span style="color:#f56c6c">拒绝原因：{{ scope.row.refundRejectReason || '未说明原因' }}</span>
                        </template>
                        <template v-else-if="scope.row.refundStatus && scope.row.refundReason">
                            <span style="color:#67c23a">退货原因：{{ scope.row.refundReason }}</span>
                        </template>
                        <template v-else>
                            <span style="color:#999">-</span>
                        </template>
                    </template>
                </el-table-column>

                <!-- ====================== 新增：物流信息列 ====================== -->
                <el-table-column label="物流信息" width="220">
                    <template v-slot="scope">
                        <span v-if="isCanceledOrExpired(scope.row)" style="color:#999">
                            订单已取消
                        </span>
                        <!-- 未支付 → 不显示 -->
                        <span v-else-if="!isPaid(scope.row)" style="color:#999">
                            支付后显示物流
                        </span>
                        <!-- 已支付 → 显示物流 -->
                        <div v-else style="font-size:12px;line-height:1.4">
                            <div>快递公司：{{scope.row.expressCompany || getExpressCompany(scope.row.id)}}</div>
                            <div>快递单号：{{scope.row.expressNo || getExpressNo(scope.row.id)}}</div>
                            <div style="color:#67c23a">物流状态：{{getExpressStatus(scope.row.id)}}</div>
                        </div>
                    </template>
                </el-table-column>

                <el-table-column prop="user.name" label="用户" width="50"></el-table-column>
                <el-table-column label="操作" align="center" width="320">
                    <template v-slot="scope">
                        <div style="display: flex; flex-wrap: wrap; gap: 4px; justify-content: center;">
                            <template v-if="isCanceledOrExpired(scope.row)">
                                <el-button size="mini" type="success" plain @click="buyAgain(scope.row)">再来一单</el-button>
                                <el-button size="mini" type="danger" plain @click="del(scope.row.id)">删除</el-button>
                            </template>
                            <template v-else-if="isPaid(scope.row)">
                                <el-button size="mini" type="danger" plain @click="del(scope.row.id)">删除</el-button>
                                <el-button size="mini" type="warning" plain @click="toComment(scope.row)">去评价</el-button>
                                <!-- 只有未申请退货或退货失败的订单才能再次申请退货 -->
                                <el-button v-if="!scope.row.refundStatus || scope.row.refundStatus === 'REJECTED'" size="mini" type="primary" plain @click="applyRefund(scope.row)">去退货</el-button>
                            </template>
                            <template v-else>
                                <el-button size="mini" type="primary" plain @click="editOrder(scope.row)">修改</el-button>
                                <el-button size="mini" type="danger" plain @click="del(scope.row.id)">删除</el-button>
                                <el-button size="mini" type="success" plain @click="goPay(scope.row)">去支付</el-button>
                            </template>
                        </div>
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
            title="修改订单信息"
            :visible.sync="dialogVisible"
            width="400px"
            :close-on-click-modal="false"
            :close-on-press-escape="false"
        >
            <el-form :model="editForm" label-width="80px" :rules="editRules" ref="editFormRef">
                <el-form-item label="联系电话" prop="userPhone">
                    <el-input v-model="editForm.userPhone" placeholder="请输入联系电话"></el-input>
                </el-form-item>
                <el-form-item label="收货地址" prop="userAddress">
                    <el-input
                        v-model="editForm.userAddress"
                        type="textarea"
                        :rows="3"
                        placeholder="请输入收货地址"
                    ></el-input>
                </el-form-item>
            </el-form>
            <template v-slot:footer>
                <el-button @click="dialogVisible = false">取消</el-button>
                <el-button type="primary" @click="submitEdit">确认修改</el-button>
            </template>
        </el-dialog>

        <!-- 评价弹窗（和上面修改弹窗保持一致写法） -->
        <el-dialog
            title="评价商品"
            :visible.sync="commentDialog"
            width="500px"
            :close-on-click-modal="false"
            :close-on-press-escape="false"
        >
            <el-form :model="commentForm" label-width="80px">
                <el-form-item label="评分">
                    <el-rate v-model="commentForm.score" :max="5"></el-rate>
                </el-form-item>
                <el-form-item label="评价内容">
                    <el-input
                        v-model="commentForm.content"
                        type="textarea"
                        rows="4"
                        placeholder="请输入评价内容"
                    ></el-input>
                </el-form-item>
                <el-form-item label="匿名评价">
                    <el-switch
                        v-model="commentForm.anonymous"
                        :active-value="1"
                        :inactive-value="0"
                        active-text="匿名"
                        inactive-text="公开"
                    ></el-switch>
                </el-form-item>
            </el-form>

            <!-- 底部按钮：和上面修改弹窗保持一致写法 -->
            <template v-slot:footer>
                <el-button @click="commentDialog = false">取消</el-button>
                <el-button type="primary" @click="submitComment">提交评价</el-button>
            </template>
        </el-dialog>

        <el-dialog
            title="申请退货"
            :visible.sync="refundDialog"
            width="500px"
            :close-on-click-modal="false"
            :close-on-press-escape="false"
        >
            <div v-if="refundOrder" style="margin-bottom: 15px;">
                <h4>商品信息</h4>
                <el-image v-if="refundOrder.goods?.cover" style="width: 100px; height: 100px" :src="refundOrder.goods.cover" fit="cover"></el-image>
                <div style="margin-top: 10px;">
                    <p>商品名称：{{ refundOrder.name }}</p>
                    <p>订单号：{{ refundOrder.orderNo }}</p>
                    <p>订单金额：¥{{ refundOrder.price }}</p>
                    <p>购买数量：{{ refundOrder.nums }}</p>
                </div>
            </div>
            <el-form :model="refundForm" label-width="80px">
                <el-form-item label="退货原因" required>
                    <el-select v-model="refundForm.reason" placeholder="请选择退货原因">
                        <el-option label="商品质量问题" value="商品质量问题"></el-option>
                        <el-option label="商品与描述不符" value="商品与描述不符"></el-option>
                        <el-option label="买错了" value="买错了"></el-option>
                        <el-option label="不想要了" value="不想要了"></el-option>
                        <el-option label="其他原因" value="其他原因"></el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="详细说明">
                    <el-input
                        v-model="refundForm.detail"
                        type="textarea"
                        rows="3"
                        placeholder="请输入详细说明（可选）"
                    ></el-input>
                </el-form-item>
            </el-form>
            <template v-slot:footer>
                <el-button @click="refundDialog = false">取消</el-button>
                <el-button type="primary" @click="submitRefund">提交申请</el-button>
            </template>
        </el-dialog>

    </div>
</template>



<script>
export default {
    name: "Type",
    data() {
        return {
            tableData: [],
            pageNum: 1,
            pageSize: 10,
            name: '',
            orderNo: '',
            total: 0,
            user: JSON.parse(localStorage.getItem('user') || '{}'),
            dialogVisible: false,
            editForm: {
                id: '',
                userPhone: '',
                userAddress: ''
            },
            editRules: {
                userPhone: [
                    { required: true, message: '请输入联系电话', trigger: 'blur' },
                    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式错误', trigger: 'blur' }
                ],
                userAddress: [
                    { required: true, message: '请输入收货地址', trigger: 'blur' },
                    { min: 5, message: '地址长度不能少于5个字符', trigger: 'blur' }
                ]
            },
            commentDialog: false,
            commentForm: {
                orderId: '',
                goodsId: '',
                userId: '',
                score: 5,
                content: '',
                anonymous: 0 // 默认不匿名
            },
            refundDialog: false,
            refundOrder: null,
            refundForm: {
                orderId: '',
                reason: '',
                detail: ''
            },
            now: Date.now(),
            countdownTimer: null,
            // 订单超时时间
            orderTimeoutMinutes: 30
        }
    },
    created() {
        this.load()
        this.startCountdownTimer()
    },
    beforeDestroy() {
        this.stopCountdownTimer()
    },


    methods: {
        load(pageNum) {
            if (pageNum) this.pageNum = pageNum
            this.$request.get('/orders/selectPage', {
                params: {
                    pageNum: this.pageNum,
                    pageSize: this.pageSize,
                    name: this.name,
                    orderNo: this.orderNo
                }
            }).then(res => {
                this.tableData = res.data?.records || []
                this.total = res.data?.total || 0
            })
        },
        startCountdownTimer() {
            this.stopCountdownTimer()
            this.countdownTimer = setInterval(() => {
                this.now = Date.now()
            }, 1000)
        },
        stopCountdownTimer() {
            if (this.countdownTimer) {
                clearInterval(this.countdownTimer)
                this.countdownTimer = null
            }
        },
        getOrderState(row) {
            if (row && row.state) {
                return row.state
            }
            return row && row.payState === 1 ? '已支付' : '待付款'
        },
        isPaid(row) {
            return row && (row.payState === 1 || this.getOrderState(row) === '已支付')
        },
        isCanceled(row) {
            return row && this.getOrderState(row) === '已取消'
        },
        isPendingPay(row) {
            return row && !this.isPaid(row) && !this.isCanceled(row) && !this.isOrderExpired(row)
        },
        isCanceledOrExpired(row) {
            return this.isCanceled(row) || this.isOrderExpired(row)
        },
        parseOrderTime(time) {
            if (!time) {
                return 0
            }
            const timestamp = new Date(String(time).replace(/-/g, '/')).getTime()
            return Number.isNaN(timestamp) ? 0 : timestamp
        },
        getRemainingMs(row) {
            if (!row || this.isPaid(row) || this.isCanceled(row)) {
                return 0
            }
            const createTime = this.parseOrderTime(row.time)
            if (!createTime) {
                return 0
            }
            const expireTime = createTime + this.orderTimeoutMinutes * 60 * 1000
            return expireTime - this.now
        },
        isOrderExpired(row) {
            return row && !this.isPaid(row) && !this.isCanceled(row) && this.getRemainingMs(row) <= 0
        },
        getOrderCountdown(row) {
            const remainingMs = Math.max(this.getRemainingMs(row), 0)
            const totalSeconds = Math.ceil(remainingMs / 1000)
            const minutes = Math.floor(totalSeconds / 60).toString().padStart(2, '0')
            const seconds = (totalSeconds % 60).toString().padStart(2, '0')
            return `${minutes}:${seconds}`
        },
        getOrderStateText(row) {
            if (this.isPaid(row)) {
                return '已支付'
            }
            if (this.isCanceled(row)) {
                return '已取消'
            }
            if (this.isOrderExpired(row)) {
                return '已超时'
            }
            return '待付款'
        },
        getOrderStateTagType(row) {
            if (this.isPaid(row)) {
                return 'success'
            }
            if (this.isCanceledOrExpired(row)) {
                return 'info'
            }
            return 'warning'
        },
        editOrder(row) {
            this.editForm = {
                id: row.id,
                userPhone: row.userPhone || '',
                userAddress: row.userAddress || ''
            }
            this.$nextTick(() => {
                if (this.$refs.editFormRef) {
                    this.$refs.editFormRef.resetFields()
                }
                this.dialogVisible = true
            })
        },

        // ====================== 支付跳转 ======================
        goPay(row) {
            if (this.isCanceledOrExpired(row)) {
                this.$notify.warning({ title: '提示', message: '订单已超时取消，请重新下单' })
                return
            }
            this.$router.push({
                path: '/pay',
                query: {
                    orderId: row.id,
                    orderNo: row.orderNo,
                    price: row.price,
                    name: row.name
                }
            })
        },
        buyAgain(row) {
            if (!row || !row.goodsId) {
                this.$notify.warning({ title: '提示', message: '商品信息不存在，无法再次购买' })
                return
            }
          this.$router.push(`/front/goodsdetail/${row.goodsId}`);

        },



        submitEdit() {
            if (!this.$refs.editFormRef) {
                this.$notify.error({ title: '错误', message: '表单加载异常，请重试' });
                return;
            }
            this.$refs.editFormRef.validate((valid) => {
                if (!valid) return
                this.$request.put('/orders/update', this.editForm).then(res => {
                    if (res.code === '200') {
                        this.$notify.success({ title: '成功', message: '修改成功' });
                        this.dialogVisible = false
                        this.load()
                    } else {
                        this.$notify.error({ title: '失败', message: res.msg || '修改失败' });
                    }
                })
            })
        },
        del(id) {
            this.$confirm('您确认删除吗？', '确认删除', { type: "warning" }).then(() => {
                this.$request.delete('/orders/delete?id=' + id).then(res => {
                    if (res.code === '200') {
                        this.$notify.success({ title: '成功', message: '删除成功' });
                        this.load(1)
                    } else {
                        this.$notify.error({ title: '失败', message: res.msg });
                    }
                })
            }).catch(() => {})
        },
        reset() {
            this.name = ''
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
        },

        // 打开评价弹窗
        toComment(row) {
            this.commentForm.orderId = row.id;
            this.commentForm.goodsId = row.goodsId;
            this.commentForm.userId = JSON.parse(localStorage.getItem('user')).id;
            this.commentDialog = true;
        },

// 提交评价
        submitComment() {
            this.$request.post('/comments/add', this.commentForm).then(res => {
                if (res.code === '200') {
                    this.$notify.success({ message: '评价成功' });
                    this.commentDialog = false;
                    this.load();
                }
            })
        },

        applyRefund(row) {
            this.refundOrder = row;
            this.refundForm = {
                orderId: row.id,
                reason: '',
                detail: ''
            };
            this.refundDialog = true;
        },

        submitRefund() {
            if (!this.refundForm.reason) {
                this.$notify.error({ message: '请选择退货原因' });
                return;
            }
            this.$request.post('/refund/apply', this.refundForm).then(res => {
                if (res.code === '200') {
                    this.$notify.success({ message: res.msg });
                    this.refundDialog = false;
                    this.load();
                } else {
                    this.$notify.error({ message: res.msg });
                }
            })
        },

        // 获取快递公司（根据订单ID生成固定假数据）
        getExpressCompany(orderId) {
            const companies = ['顺丰速运', '中通快递', '圆通速递', '申通快递', '韵达快递', 'EMS', '京东物流'];
            return companies[orderId % companies.length];
        },

        // 获取快递单号（根据订单ID生成固定假数据）
        getExpressNo(orderId) {
            const prefixes = ['SF', 'ZT', 'YT', 'ST', 'YD', 'EMS', 'JD'];
            const prefix = prefixes[orderId % prefixes.length];
            const random = Math.floor(Math.random() * 10000000000).toString().padStart(10, '0');
            return prefix + random;
        },

        // 获取物流状态（根据订单ID生成固定假数据）
        getExpressStatus(orderId) {
            const statuses = [
                '【已揽收】快递员已取件，正在前往网点',
                '【运输中】快件已到达【北京转运中心】',
                '【派送中】快递员正在派送，请保持电话畅通',
                '【已签收】快件已签收，感谢使用'
            ];
            return statuses[orderId % statuses.length];
        }
    },



}
</script>

<style scoped>
.countdown-text {
    margin-top: 5px;
    font-size: 12px;
    color: #e6a23c;
}
</style>
