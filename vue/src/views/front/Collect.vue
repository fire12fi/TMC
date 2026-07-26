<template>
    <div style="margin: 10px auto;min-height: 90vh;width: 70%">
        <!--顶部+搜索框-->
        <div style="display: flex;justify-content: space-between;align-items: center">
            <div>
                <h1 style="border-left: 5px solid #ff6700;padding-left: 7px;font-size: 22px;color:#303133;">我的收藏</h1>
            </div>
        </div>

        <div>
            <el-row :gutter="20" v-if="collects.length > 0">
                <el-col :span="6" v-for="(item,index) in collects" :key="index" style="margin-top: 10px">
                    <el-card :body-style="{ padding: '0px' }" class="card-item">
                        <img :src="item.chineseMedicine.cover" alt="" style="width: 100%;height: 200px" @click="goDetail(item.goodsId)">
                        <div style="padding: 10px" >
                            <div style="margin-top: 3px;font-size: 13px" @click="goDetail(item.goodsId)">
                                {{item.chineseMedicine.name}}
                            </div>
                            <div style="margin-top: 5px;font-size: 11px;color: #909399;white-space: nowrap;overflow: hidden;text-overflow: ellipsis;" @click="goDetail(item.goodsId)">
                                {{item.chineseMedicine.content}}
                            </div>
                            <div style="display: flex;justify-content: space-between;align-items: center;margin-top: 10px">
                                <div style="font-size: 20px;color: #FFA500;font-weight: 600">
                                    ￥{{item.chineseMedicine.price}}
                                </div>

                                <div>
                                    <el-button type="text" style="color: orangered" @click="del(item)">取消收藏</el-button>
                                </div>
                            </div>
                        </div>
                    </el-card>
                </el-col>
            </el-row>
        </div>

        <div v-if="collects.length == 0">
            <el-empty  description="您还未收藏哟~"></el-empty>
        </div>
    </div>
</template>

<script>
export default {
    name: "chineseMedicine",
    data(){
        return{
            collects: [],
        }
    },
    created() {
        this.loadCollect()
    },
    methods:{
        loadCollect(){
            this.$request.get('/collect/myCollect').then(res => {
                this.collects = res.data
            })
        },
        goDetail(goodsId){
            this.$router.push('/front/goodsdetail/' + goodsId)
        },
        del(row) {
            // 第一步：先检查商品ID是否有效（避免传空值）
            if (!row.goodsId || row.goodsId <= 0) {
                this.$notify.error({title: '失败', message: '商品ID无效', showClose: false, duration: 2000});
                return;
            }
            // 第二步：把商品ID拼到请求地址里，发给后端
            this.$request.delete(`/collect/delete?goodsId=${row.goodsId}`)
                .then(res => {
                    if (res.code === '200') {
                        this.$notify.success({title: '成功', message: '已取消收藏', showClose: false, duration: 2000});
                        this.loadCollect(); // 取消后刷新收藏列表
                    } else {
                        this.$notify.error({title: '失败', message: res.msg || '取消收藏失败', showClose: false, duration: 2000});
                    }
                })
                .catch(err => {
                    console.error("取消收藏出错：", err);
                    this.$notify.error({title: '失败', message: '网络问题，请重试', showClose: false, duration: 2000});
                });
        }
    }
}
</script>

<style scoped>
.card-item:hover{
    cursor: pointer;
    transform: scale(1.03);
}
</style>