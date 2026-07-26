<template>
    <div style="width: 60%;min-height: 90vh;margin: 10px auto" v-if="Object.keys(goods).length">
        <div style="display: flex">
            <div style="flex: 4">
                <el-image
                    style="width: 400px; height: 300px"
                    :src="goods?.cover || '@/assets/default-cover.png'"
                    fit="cover"
                    :preview-src-list="[goods?.cover || '@/assets/default-cover.png']">
                </el-image>
            </div>
            <div style="flex: 6">
                <div style="padding: 0 15px">
                    <b style="font-size: 20px;color: #303133;">{{goods?.name || '暂无名称'}}</b>
                </div>
                <div style="padding: 0 15px;margin-top: 10px;">
                    <p style="font-size: 11px;color: #606266;line-height: 17px;">{{goods?.content || '暂无描述'}}</p>
                    <div style="border-bottom: 1px dashed #eaeaea;margin-top: 10px"></div>
                </div>
                <div style="display: flex;padding: 0 15px;margin-top: 20px;align-items: center">
                    <div>
                        <span style="font-size: 11px;color: #606266">价格：</span>
                        <span style="font-size: 17px;color: #ff6700;font-weight: bold">￥{{goods?.price || 0}}</span>
                    </div>
                    <div style="margin-left: 20px">
                        <span style="font-size: 11px;color: #606266">库存：{{goods?.store || 0}}</span>
                    </div>
                    <div style="margin-left: 20px">
                        <span style="font-size: 11px;color: #606266">累计热销：{{goods?.sales || 0}}</span>
                    </div>
                    <div v-if="goods?.isPrescription === 1" style="margin-left: 20px">
                        <el-tag type="danger">处方药</el-tag>
                    </div>
                </div>
                <div style="padding: 0 15px;margin-top: 20px">
                    <span style="font-size: 11px;color: #606266">上架时间：{{goods?.createDate || '暂无时间'}}</span>
                </div>
                <div style="display: flex;padding: 0 15px;margin-top: 15px;gap: 20px">
                    <div>
                        <el-input-number v-model="num" @change="handleChange" :min="1" :max="10" label="购买数量"></el-input-number>
                    </div>
                    <div>
                        <el-button type="primary" style="width: 180px" @click="buy">立即购买</el-button>
                    </div>
                    <div>
                        <el-button
                            :type="isCollect ? 'danger' : 'warning'"
                            style="width: 180px"
                            :loading="collectLoading"
                            @click="handleCollect">
                            <i class="el-icon-star" :style="{color: isCollect ? '#fff' : ''}"></i>
                            {{isCollect ? '已收藏' : '收藏'}}
                        </el-button>
                    </div>
                </div>
                <div v-if="goods?.isPrescription === 1" style="padding: 10px 15px;margin-top: 10px;color: #E6A23C;font-size: 12px;">
                    <i class="el-icon-warning"></i> 本品为处方药，请先咨询药师上传处方后再购买
                </div>
            </div>
        </div>

        <div style="margin-top: 30px">
            <el-card>
                <el-tabs v-model="activeName" type="card" @tab-click="handleClick">
                    <el-tab-pane label="详细介绍" name="goods">
                        <div class="w-e-text" v-html="goods?.marketingContent || '暂无详细介绍'"></div>
                    </el-tab-pane>
                    <el-tab-pane label="购买须知" name="notice">
                        <div style="padding: 25px;">
                            <h3 style="color: #333;margin: 15px 0;">购买说明</h3>
                            <div>
                                <div style="margin: 10px 0;color: #666;">1、正品保证</div>
                                <div style="margin: 10px 0;color: #666;">2、7天无理由退货</div>
                                <div style="margin: 10px 0;color: #666;">3、全国包邮</div>
                                <div style="margin: 10px 0;color: #666;">4、售后无忧</div>
                            </div>
                        </div>
                    </el-tab-pane>
                    <!-- 新增用户评价标签栏 -->
                    <el-tab-pane label="用户评价" name="comment">
                        <div style="padding: 25px;">
                            <!-- 评价统计 -->
                            <div style="display: flex; align-items: center; margin-bottom: 20px;">
                                <div style="text-align: center; flex: 1;">
                                    <div style="font-size: 32px; color: #ff6700; font-weight: bold;">{{commentStats.totalScore || 0}}</div>
                                    <div style="font-size: 14px; color: #666; margin-top: 5px;">综合评分</div>
                                </div>


                                <div style="flex: 3;">
                                    <div v-for="(item, index) in [5,4,3,2,1]" :key="index" style="display: flex; align-items: center; margin: 8px 0;">
                                        <span style="width: 40px; font-size: 12px; color: #666;">{{item}}星</span>
                                        <el-progress
                                            :percentage="item === 5 ? commentStats.star5 :
                                                         item === 4 ? commentStats.star4 :
                                                         item === 3 ? commentStats.star3 :
                                                         item === 2 ? commentStats.star2 :
                                                     commentStats.star1"
                                            :stroke-width="10"
                                            style="width: 200px; margin: 0 10px;"
                                            color="#ff6700">
                                        </el-progress>
                                        <span style="font-size: 12px; color: #666;">
                                             {{      item === 5 ? commentStats.star5 :
                                                     item === 4 ? commentStats.star4 :
                                                     item === 3 ? commentStats.star3 :
                                                     item === 2 ? commentStats.star2 :
                                                        commentStats.star1
                                            }}%
                                        </span>

                                    </div>
                                </div>
                            </div>


                            <!-- 评价列表 -->
                            <div style="margin-top: 30px;">
                                <div v-if="comments.length > 0">
                                    <div v-for="(comment, index) in comments" :key="index" style="border-bottom: 1px solid #eaeaea; padding: 15px 0;">
                                        <div style="display: flex; justify-content: space-between; align-items: center;">
                                            <div style="font-size: 14px; color: #333; font-weight: bold;">
                                                {{ comment.anonymous ? "匿名用户" : (comment.userName || "匿名用户") }}
                                            </div>
                                            <div style="font-size: 12px; color: #999;">
                                                {{ new Date(comment.createTime).toLocaleString() || '暂无时间' }}
                                            </div>
                                        </div>
                                        <div style="margin: 10px 0;">
                                            <el-rate
                                                v-model="comment.score"
                                                disabled
                                                size="small"
                                                :max="5">
                                            </el-rate>
                                        </div>
                                        <div style="font-size: 14px; color: #666; line-height: 1.6;">{{comment.content || '暂无评价内容'}}</div>

                                    </div>
                                </div>
                                <div v-else style="text-align: center; padding: 30px 0;">
                                    <el-empty description="暂无用户评价"></el-empty>
                                </div>

                                <!-- 分页 -->
                                <div style="margin-top: 20px; text-align: right;">
                                    <el-pagination
                                        @size-change="handleSizeChange"
                                        @current-change="handleCurrentChange"
                                        :current-page="pageInfo.currentPage"
                                        :page-sizes="[5, 10, 20]"
                                        :page-size="pageInfo.pageSize"
                                        layout="total, sizes, prev, pager, next, jumper"
                                        :total="pageInfo.total">
                                    </el-pagination>
                                </div>
                            </div>
                        </div>
                    </el-tab-pane>
                </el-tabs>
            </el-card>
        </div>
    </div>
    <div v-else style="text-align: center; padding: 50px 0;">
        <el-empty description="暂无商品数据"></el-empty>
    </div>
</template>

<script>
export default {
    name: "GoodsDetail",
    data(){
        return{
            id: null,
            goods: {},
            num: 1,
            activeName: 'goods',
            isCollect: false,
            collectLoading: false,
            collectLock: false, // 新增收藏防重复点击锁
            // 新增评价相关数据
            comments: [], // 评价列表
            commentStats: { // 评价统计
                totalScore: 0, // 综合评分
                star5: 0, // 5星占比
                star4: 0, // 4星占比
                star3: 0, // 3星占比
                star2: 0, // 2星占比
                star1: 0  // 1星占比
    },
        pageInfo: { // 分页信息
            currentPage: 1,
                pageSize: 5,
                total: 0
        }
    }
    },
    created() {
        this.id = this.$route.params.id || this.$route.query.id || null;
        if (!this.id || isNaN(Number(this.id)) || Number(this.id) <= 0) {
            this.$message.error("商品ID不合法！");
            setTimeout(() => {
                this.$router.go(-1);
            }, 1500);
            return;
        }
        this.id = Number(this.id);
        this.loadGoods();
        this.loadComments(); // 加载评价数据
    },
    methods:{
        loadGoods(){
            const loading = this.$loading({
                lock: true,
                text: '加载商品详情中...',
                spinner: 'el-icon-loading',
                background: 'rgba(0, 0, 0, 0.7)'
            });

            this.$request.get(`/goods/selectById?id=${this.id}`)
                .then(res => {
                    if (res && res.data) {
                        this.goods = res.data;
                        //获取收藏字段，并转为bool类型
                        const isCollectStr = String(res.data.isCollect || "0");
                        this.isCollect = isCollectStr === "1"; // "1"=收藏(true)，其他=未收藏(false)
                    }  else {
                        this.$message.warning("商品数据为空！");
                    }
                })
                .catch(err => {
                    console.error("加载商品详情失败：", err);
                    this.$message.error("加载商品详情失败，请稍后重试！");
                })
                .finally(() => {
                    loading.close();
                });
        },
        // 新增：加载评价数据
        loadComments() {
            const loading = this.$loading({
                lock: true,
                text: '加载用户评价中...',
                spinner: 'el-icon-loading',
                background: 'rgba(0, 0, 0, 0.1)'
            });

            // 注意：如果接口不分页，可移除pageNum/pageSize参数
            this.$request.get(`/comments/list?goodsId=${this.id}&pageNum=${this.pageInfo.currentPage}&pageSize=${this.pageInfo.pageSize}`)
                .then(res => {
                    if (res && res.code === "200" && res.data) {
                        // 适配实际接口结构：res.data 直接是评价列表
                        this.comments = res.data || [];
                        // 分页total：如果接口返回所有数据，total就是数组长度；如果接口分页，需确认返回total字段
                        this.pageInfo.total = res.data.length; // 临时方案，若接口有分页total则替换

                        // 评价统计：需要手动计算（因为接口未返回stats）
                        this.calcCommentStats();
                    } else {
                        this.$message.warning("暂无用户评价");
                        this.comments = [];
                        this.pageInfo.total = 0;
                    }
                })
                .catch(err => {
                    console.error("加载评价失败：", err);
                    this.$message.error("加载用户评价失败，请稍后重试！");
                })
                .finally(() => {
                    loading.close();
                });
        },


        calcCommentStats() {
            const total = this.comments.length;
            if (total === 0) {
                this.commentStats = {
                    totalScore: 0,
                    star5: 0,
                    star4: 0,
                    star3: 0,
                    star2: 0,
                    star1: 0
                };
                return;
            }

            // 统计各星级数量
            const star5Count = this.comments.filter(item => item.score === 5).length;
            const star4Count = this.comments.filter(item => item.score === 4).length;
            const star3Count = this.comments.filter(item => item.score === 3).length;
            const star2Count = this.comments.filter(item => item.score === 2).length;
            const star1Count = this.comments.filter(item => item.score === 1).length;

            // 计算综合评分（保留1位小数）
            const totalScore = (
                (5 * star5Count + 4 * star4Count + 3 * star3Count + 2 * star2Count + 1 * star1Count) / total
            ).toFixed(1);

            // 计算各星级占比（百分比）
            this.commentStats = {
                totalScore: Number(totalScore),
                star5: Math.round((star5Count / total) * 100),
                star4: Math.round((star4Count / total) * 100),
                star3: Math.round((star3Count / total) * 100),
                star2: Math.round((star2Count / total) * 100),
                star1: Math.round((star1Count / total) * 100)
            };
        },
        // 新增：分页大小改变
        handleSizeChange(val) {
            this.pageInfo.pageSize = val;
            this.loadComments();
        },
        // 新增：当前页改变
        handleCurrentChange(val) {
            this.pageInfo.currentPage = val;
            this.loadComments();
        },
        handleCollect() {
            // 1. 读取全局用户信息
            const user = this.$root.user || JSON.parse(localStorage.getItem('user'));
            // 2. 校验登录状态
            if (!user) {
                this.$notify.warning({
                    title: '提示',
                    message: '请先登录后再下单',
                    showClose: false,
                    duration: 2000
                });
                this.$router.push('/login');
                return;
            }

            if (this.collectLock) return;
            this.collectLock = true;

            const loading = this.$loading({
                lock: true,
                text: this.isCollect ? '取消收藏中...' : '收藏中...',
                spinner: 'el-icon-loading',
                background: 'rgba(0, 0, 0, 0.7)'
            });

            const currentCollectState = this.isCollect; // 缓存当前布尔状态
            this.id = Number(this.id);
            if (!this.id || this.id <= 0) {
                this.$message.error("商品ID无效，请刷新页面！");
                loading.close();
                this.collectLock = false;
                return;
            }

            let requestPromise;
            if (currentCollectState) {
                requestPromise = this.$request.delete(`/collect/delete?goodsId=${this.id}`);
            } else {
                requestPromise = this.$request.post(`/collect/add`, { goodsId: this.id });
            }

            requestPromise
                .then(res => {
                    console.log("接口返回：", res);
                    if (res && (res.code === "200" || res.code === "201")) {
                        // 状态切换逻辑不变（布尔值翻转），和后端String类型无关
                        this.isCollect = !currentCollectState;
                        const tipText = this.isCollect ? '收藏成功！' : '取消收藏成功！';
                        this.$message.success(tipText);
                    } else {
                        this.$message.warning(res?.msg || "操作失败，请稍后重试！");
                    }
                })
                .catch(err => {
                    console.error("操作失败：", err);
                    if (err.response && err.response.data.code === "201") {
                        this.isCollect = !currentCollectState;
                        this.$message.success("取消收藏成功！");
                    } else {
                        this.$message.error(`${currentCollectState ? '取消收藏' : '收藏'}失败，请稍后重试！`);
                    }
                })
                .finally(() => {
                    loading.close();
                    this.collectLock = false;
                });
        },
        handleChange(value) {
            this.num = value;
            console.log("购买数量：", this.num);
        },
        handleClick(tab, event) {
            console.log(tab, event);
            // 切换到评价标签时如果数据为空，重新加载
            if (tab.name === 'comment' && this.comments.length === 0) {
                this.loadComments();
            }
        },
        buy() {
            // 1. 读取全局用户信息
            const user = this.$root.user || JSON.parse(localStorage.getItem('user'));
            // 2. 校验登录状态
            if (!user) {
                this.$notify.warning({
                    title: '提示',
                    message: '请先登录后再下单',
                    showClose: false,
                    duration: 2000
                });
                this.$router.push('/login');
                return;
            }

            // 3. 下单前一次性提示所有缺失的收货信息，并停留在当前商品页
            const missingProfileFields = [
                { key: 'phone', name: '手机号' },
                { key: 'address', name: '收货地址' }
            ].filter(field => !user[field.key] || !String(user[field.key]).trim());

            if (missingProfileFields.length > 0) {
                this.$notify.error({
                    title: '提示',
                    message: `你的${missingProfileFields.map(field => field.name).join('和')}未填写，请先补充个人信息`,
                    showClose: false,
                    duration: 2000
                });
                return;
            }

            // 4. 校验商品和数量（不变）
            if (!this.goods || !this.goods.id) {
                this.$notify.error({ title: '错误', message: '商品信息异常', duration: 2000 });
                return;
            }
            if (!this.num || this.num <= 0) {
                this.$notify.error({ title: '错误', message: '请选择有效购买数量', duration: 2000 });
                return;
            }

            // 5. 处方药提示：检查用户是否有已回复的咨询记录
            if (this.goods.isPrescription === 1) {
                this.checkConsultAndBuy(user.id, this.goods.id);
                return;
            }

            // 6. 组装数据（使用全局的 user，不是 this.user）
            this.doOrder(user);
        },

        checkConsultAndBuy(userId, goodsId) {
            this.$request.get('/consult/hasApprovedConsult', {
                params: { userId, goodsId }
            }).then(res => {
                if (res.code === '200' && res.data) {
                    // 有已回复的咨询记录，允许直接购买
                    const user = this.$root.user || JSON.parse(localStorage.getItem('user'));
                    this.doOrder(user);
                } else {
                    // 没有已回复的咨询记录，弹出提示
                    this.$confirm('本品为处方药，请先咨询药师上传处方再进行购买', '提示', {
                        distinguishCancelAndClose: true,
                        confirmButtonText: '咨询药师',
                        cancelButtonText: '取消',
                        type: 'warning'
                    }).then(() => {
                        this.$router.push({ path: '/front/consult', query: { goodsId: this.goods.id, goodsName: this.goods.name } });
                    }).catch(action => {
                        // 取消或关闭，不做任何操作
                    });
                }
            }).catch(err => {
                console.error('检查咨询记录失败：', err);
                this.$notify.error({ title: '错误', message: '检查咨询记录失败', duration: 2000 });
            });
        },

        doOrder(user) {
            const data = {
                name: this.goods.name,
                goodsId: this.goods.id,
                price: this.goods.price * this.num,
                nums: this.num,
                userName: user.username,
                userPhone: user.phone,
                userAddress: user.address,
                userId: user.id
            };

            this.$request.post('/orders/add', data).then(res => {
                if (res.code === '200') {
                    this.$notify.success({ title: '成功', message: '下单成功，请尽快支付', duration: 2000 });
                    this.$router.push('/front/order');
                } else {
                    this.$notify.error({ title: '失败', message: res.msg || '下单失败', duration: 2000 });
                }
            }).catch(err => {
                console.error('下单失败：', err);
                this.$notify.error({ title: '错误', message: '网络异常，下单失败', duration: 2000 });
            });
        }
    }
}
</script>

<style scoped>
.el-image__error {
    background-color: #f5f5f5;
}
.el-icon-star {
    margin-right: 5px;
}
.el-progress-bar__inner {
    background-color: #ff6700 !important;
}
.el-rate__icon {
    color: #ff6700 !important;
}
</style>
