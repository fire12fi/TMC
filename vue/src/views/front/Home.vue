<template>
    <div class="homeContainer">
        <!-- 分类栏与轮播图布局 -->
        <div class="carousel-margin">
            <div style="flex: 2;background-color: #606266;box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);height: 400px; border-radius: 8px;">
                <div v-for="(item,index) in types" :key="index" class="type-item" @click="goPage('/front/goods')">
                    <span>{{item.name}}</span>
                    <i style="color: #fff;" class="el-icon-arrow-right"></i>
                </div>
            </div>
            <div style="flex: 8; margin-left: 10px; border-radius: 8px; overflow: hidden; box-shadow: 0 2px 15px rgba(0, 0, 0, 0.1);">
                <el-carousel height="400px" :interval="5000" indicator-position="bottom">
                    <el-carousel-item v-for="item in carousels" :key="item.id">
                        <img
                            :src="item.cover"
                            class="carousel-img"
                            @click="goToDetail(item.goodsId)"
                            @mouseenter="handleImgHover($event, true)"
                            @mouseleave="handleImgHover($event, false)"
                        >
                    </el-carousel-item>
                </el-carousel>
            </div>
        </div>

        <!-- 新品上架 -->
        <div class="section">
            <div class="section-header">
                <div class="section-title">
                    <h1>新品上架</h1>
                </div>
                <el-link href="/front/goods" :underline="false">查看更多>></el-link>
            </div>
            <div>
                <el-row :gutter="20">
                    <el-col :span="6" v-for="(item,index) in timeGoods" :key="index">
                        <div class="goods-card" @click="goToDetail(item.id)">
                            <el-card :body-style="{ padding: '0px' }">
                                <img :src="item.cover" alt="" class="goods-img">
                                <div class="goods-info">
                                    <div class="goods-name">{{item.name}}</div>
                                    <div class="goods-desc">{{item.descr}}</div>
                                    <div class="goods-footer">
                                        <div class="goods-price">￥{{item.price}}</div>
                                        <div class="goods-sales">累计热销：{{item.sales}}</div>
                                    </div>
                                </div>
                            </el-card>
                        </div>
                    </el-col>
                </el-row>
            </div>
        </div>

        <!-- 热销商品 -->
        <div class="section">
            <div class="section-header">
                <div class="section-title orange">
                    <h1>热销榜单</h1>
                </div>
                <el-link href="/front/goods" :underline="false">查看更多>></el-link>
            </div>
            <div>
                <el-row :gutter="20">
                    <el-col :span="6" v-for="(item,index) in salesGoods" :key="index">
                        <div class="goods-card" @click="goToDetail(item.id)">
                            <el-card :body-style="{ padding: '0px' }">
                                <div class="sales-badge" v-if="index < 3">{{index + 1}}</div>
                                <img :src="item.cover" alt="" class="goods-img">
                                <div class="goods-info">
                                    <div class="goods-name">{{item.name}}</div>
                                    <div class="goods-desc">{{item.descr}}</div>
                                    <div class="goods-footer">
                                        <div class="goods-price">￥{{item.price}}</div>
                                        <div class="goods-sales">累计热销：{{item.sales}}</div>
                                    </div>
                                </div>
                            </el-card>
                        </div>
                    </el-col>
                </el-row>
            </div>
        </div>

        <!-- 优惠活动区 -->
        <div class="section">
            <div class="promotion-banner">
                <div class="promotion-left">
                    <div class="promotion-title">限时特惠</div>
                    <div class="promotion-subtitle">精选中药，全场低至5折</div>
                    <div class="promotion-countdown">
                        <span class="countdown-label">距结束还剩</span>
                        <span class="countdown-num">{{ String(countdownHours).padStart(2, '0') }}</span>
                        <span class="countdown-sep">:</span>
                        <span class="countdown-num">{{ String(countdownMinutes).padStart(2, '0') }}</span>
                        <span class="countdown-sep">:</span>
                        <span class="countdown-num">{{ String(countdownSeconds).padStart(2, '0') }}</span>
                    </div>
                </div>
                <div class="promotion-right">
                    <el-button type="primary" size="large" @click="goPage('/front/goods')">立即抢购</el-button>
                </div>
            </div>
        </div>

        <!-- 中药知识科普 -->
        <div class="section">
            <div class="section-header">
                <div class="section-title green">
                    <h1>中药知识</h1>
                </div>
            </div>
            <div class="knowledge-grid">
                <div class="knowledge-card" v-for="(item,index) in knowledgeList" :key="index">
                    <div class="knowledge-icon" :style="{background: item.bgColor}">{{item.icon}}</div>
                    <div class="knowledge-content">
                        <div class="knowledge-title">{{item.title}}</div>
                        <div class="knowledge-desc">{{item.desc}}</div>
                        <div class="knowledge-tag">{{item.tag}}</div>
                    </div>
                </div>
            </div>
        </div>

        <!-- 底部信息 -->
        <div class="footer-info">
            <div class="footer-item">
                <i class="el-icon-shield"></i>
                <span>正品保障</span>
            </div>
            <div class="footer-item">
                <i class="el-icon-truck"></i>
                <span>极速配送</span>
            </div>
            <div class="footer-item">
                <i class="el-icon-headphones"></i>
                <span>专业药师</span>
            </div>
            <div class="footer-item">
                <i class="el-icon-refresh-left"></i>
                <span>无忧退换</span>
            </div>
        </div>
    </div>
</template>

<script>
export default {
    name: 'Home',
    data() {
        return {
            carousels: [],
            types: [],
            timeGoods: [],
            salesGoods: [],
            // 倒计时状态
            countdownHours: 23,
            countdownMinutes: 59,
            countdownSeconds: 59,
            knowledgeList: [
                {
                    icon: '📚',
                    bgColor: 'linear-gradient(135deg, #11998e 0%, #38ef7d 100%)',
                    title: '中药煎煮方法',
                    desc: '正确的煎煮方法能最大程度发挥药效。一般药物先用冷水浸泡30分钟，用水量以高出药面为度。解表药、清热药宜武火急煎，时间较短；补益药需文火慢煎，时间较长。有些药物需要特殊处理，如先煎、后下、包煎、另煎等，需根据医嘱操作。',
                    tag: '用药指南'
                },
                {
                    icon: '⚖️',
                    bgColor: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
                    title: '中药配伍原则',
                    desc: '中药配伍有"七情"之说，包括单行、相须、相使、相畏、相杀、相恶、相反。合理的配伍能增强药效、降低毒性，如麻黄配桂枝增强发汗效果。反之，配伍不当可能产生毒副作用，如甘草反甘遂，需严格遵循中医理论。',
                    tag: '用药指南'
                },
                {
                    icon: '🌡️',
                    bgColor: 'linear-gradient(135deg, #fc4a1a 0%, #f7b733 100%)',
                    title: '中药的四气五味',
                    desc: '四气指寒热温凉四种药性，寒凉药清热泻火，温热药温中散寒。五味指辛甘酸苦咸，辛味发散行气，甘味补益调和，酸味收敛固涩，苦味泄热燥湿，咸味软坚散结。掌握四气五味有助于正确选用中药。',
                    tag: '基础知识'
                },
                {
                    icon: '📍',
                    bgColor: 'linear-gradient(135deg, #c0c0aa 0%, #1e3a5f 100%)',
                    title: '中药归经理论',
                    desc: '归经指药物对机体某部分的选择性作用，如麻黄归肺经、黄连归心经。归经理论指导临床用药，如咳嗽多选用归肺经药物，失眠多选用归心经药物。正确运用归经可提高疗效，减少不良反应。',
                    tag: '基础知识'
                },
                {
                    icon: '🔥',
                    bgColor: 'linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%)',
                    title: '中药炮制方法',
                    desc: '炮制是中药加工的重要环节，通过蒸、煮、炒、炙、煅等方法改变药性、降低毒性、增强疗效。如大黄生用泻下力强，酒制后泻下作用缓和并增强活血功效；附子经炮制后毒性降低，更安全有效。',
                    tag: '用药指南'
                },
                {
                    icon: '💊',
                    bgColor: 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)',
                    title: '中药服用禁忌',
                    desc: '服用中药需注意禁忌，如孕妇慎用活血药、泻下药；脾胃虚寒者慎用寒凉药；服药期间忌食生冷、油腻、辛辣食物。此外，中药与西药可能发生相互作用，服用前应咨询医师或药师。',
                    tag: '用药指南'
                }
            ]
        }
    },
    created() {
        this.loadType()
        this.loadCarousel()
        this.loadTimeGoods()
        this.loadSaleGoods()
        this.startCountdown()
    },
    beforeDestroy() {
        if (this.countdownTimer) {
            clearInterval(this.countdownTimer)
        }
    },
    methods: {
        loadCarousel(){
            this.$request.get('/carousel/selectAll').then(res => {
                this.carousels = res.data
            })
        },
        loadType(){
            this.$request.get('/type/selectAll').then(res => {
                this.types = res.data
            })
        },
        loadTimeGoods(){
            this.$request.get('/goods/times').then(res => {
                this.timeGoods = res.data
            })
        },
        loadSaleGoods(){
            this.$request.get('/goods/sales').then(res => {
                this.salesGoods = res.data
            })
        },
        goPage(url){
            location.href = url
        },
        goToDetail(goodsId) {
            this.$router.push(`/front/goodsdetail/${goodsId}`);
        },
        handleImgHover(e, isHover) {
            if (isHover) {
                e.target.style.transform = 'scale(1.02)';
            } else {
                e.target.style.transform = 'scale(1)';
            }
        },
        startCountdown() {
            this.countdownTimer = setInterval(() => {
                if (this.countdownSeconds > 0) {
                    this.countdownSeconds--
                } else if (this.countdownMinutes > 0) {
                    this.countdownMinutes--
                    this.countdownSeconds = 59
                } else if (this.countdownHours > 0) {
                    this.countdownHours--
                    this.countdownMinutes = 59
                    this.countdownSeconds = 59
                } else {
                    // 倒计时结束，重新开始
                    this.countdownHours = 23
                    this.countdownMinutes = 59
                    this.countdownSeconds = 59
                }
            }, 1000)
        }
    }
}
</script>

<style scoped>
.homeContainer{
    width: 70%;
    margin: 0 auto;
    min-height: 90vh;
    padding-bottom: 50px;
}

.carousel-margin{
    margin: 10px 0;
    display: flex;
}

.carousel-img{
    width: 100%;
    height: 100%;
    object-fit: cover;
    cursor: pointer;
    transition: transform 0.3s ease;
}

.type-item{
    padding: 0 30px;
    margin: 10px 0;
    height: 33px;
    line-height: 33px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: 12px;
    color: #fff;
    cursor: pointer;
}

.type-item:hover{
    background-color: #ff6700;
}

/* 通用区块样式 */
.section {
    margin-top: 40px;
}

.section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
}

.section-title {
    border-left: 5px solid #ff6700;
    padding-left: 7px;
    color: #303133;
    font-size: 12px;
}

.section-title.orange h1 { color: #ff6700; }
.section-title.green h1 { color: #52c41a; }
.section-title.blue h1 { color: #1890ff; }

/* 商品卡片 */
.goods-card {
    margin-top: 10px;
    cursor: pointer;
    position: relative;
}

.goods-card:hover .el-card {
    transform: scale(1.03);
    transition: transform 0.3s ease;
    box-shadow: 0 10px 30px rgba(0,0,0,0.1);
}

.goods-img {
    width: 100%;
    height: 200px;
}

.goods-info {
    padding: 10px;
}

.goods-name {
    margin-top: 3px;
    font-size: 13px;
}

.goods-desc {
    margin-top: 5px;
    font-size: 11px;
    color: #909399;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}

.goods-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 10px;
}

.goods-price {
    font-size: 20px;
    color: #FFA500;
    font-weight: 600;
}

.goods-sales {
    font-size: 11px;
    color: #909399;
}

.sales-badge {
    position: absolute;
    top: 10px;
    left: 10px;
    width: 28px;
    height: 28px;
    background: linear-gradient(135deg, #ff6700, #ff8c00);
    color: #fff;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 14px;
    font-weight: bold;
    z-index: 10;
}

/* 优惠活动横幅 */
.promotion-banner {
    background: linear-gradient(135deg, #ff6700 0%, #ff8c00 100%);
    border-radius: 12px;
    padding: 30px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    color: #fff;
}

.promotion-title {
    font-size: 28px;
    font-weight: bold;
    margin-bottom: 10px;
}

.promotion-subtitle {
    font-size: 16px;
    opacity: 0.9;
    margin-bottom: 20px;
}

.promotion-countdown {
    display: flex;
    align-items: center;
}

.countdown-label {
    font-size: 14px;
    margin-right: 10px;
}

.countdown-num {
    background: rgba(255,255,255,0.2);
    padding: 8px 15px;
    border-radius: 8px;
    font-size: 24px;
    font-weight: bold;
}

.countdown-sep {
    font-size: 24px;
    margin: 0 5px;
}

.promotion-right {
    margin-right: 50px;
}

/* 知识科普区 */
.knowledge-grid {
    display: flex;
    flex-wrap: wrap;
    gap: 20px;
}

.knowledge-card {
    width: calc(33.333% - 14px);
    background: #fff;
    border-radius: 12px;
    overflow: hidden;
    box-shadow: 0 2px 10px rgba(0,0,0,0.05);
    cursor: pointer;
    transition: all 0.3s ease;
}

.knowledge-card:hover {
    transform: translateY(-5px);
    box-shadow: 0 10px 25px rgba(0,0,0,0.1);
}

.knowledge-icon {
    width: 100%;
    height: 150px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 56px;
}

.knowledge-content {
    padding: 15px;
}

.knowledge-title {
    font-size: 16px;
    font-weight: bold;
    color: #303133;
    margin-bottom: 8px;
}

.knowledge-desc {
    font-size: 13px;
    color: #606266;
    line-height: 1.6;
    margin-bottom: 10px;
}

.knowledge-tag {
    display: inline-block;
    background: #f6ffed;
    color: #52c41a;
    padding: 3px 10px;
    border-radius: 10px;
    font-size: 12px;
}

/* 底部服务保障 */
.footer-info {
    display: flex;
    justify-content: center;
    gap: 80px;
    margin-top: 50px;
    padding: 30px;
    background: #fafafa;
    border-radius: 12px;
}

.footer-item {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 14px;
    color: #606266;
}

.footer-item i {
    font-size: 20px;
    color: #52c41a;
}
</style>
