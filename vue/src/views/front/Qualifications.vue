<template>
    <!-- 核心：外层容器强制居中+压缩宽度，解决右侧留白 -->
    <div style="margin: 20px auto !important; width: 90% !important; max-width: 1200px !important; min-height: 90vh; padding: 0 !important; box-sizing: border-box;">
        <el-card style="height: 100%; padding: 15px; box-shadow: 0 2px 12px rgba(0,0,0,0.1);">
            <!-- 搜索栏：紧凑布局，避免分散 -->
            <div style="margin-bottom: 15px; display: flex; align-items: center; gap: 10px; justify-content: center;">
                <el-input style="width: 200px;" placeholder="中药名称" v-model="medicineName"></el-input>
                <el-input style="width: 200px;" placeholder="资质类型" v-model="qualType"></el-input>
                <el-button type="success" plain @click="load(1)" style="height: 40px;">查询</el-button>
                <el-button type="info" plain @click="reset" style="height: 40px;">重置</el-button>
            </div>

            <!-- 表格：100%宽度+固定布局，列宽紧凑分配 -->
            <el-table :data="tableData" stripe style="width: 100% !important; table-layout: fixed !important;">
                <!-- 左侧列紧凑宽度 -->
                <el-table-column prop="medicineName" label="中药名称" :show-overflow-tooltip="true" width="100" style="width: 100px !important;"></el-table-column>
                <el-table-column prop="qualType" label="资质类型" :show-overflow-tooltip="true" width="120" style="width: 120px !important;"></el-table-column>
                <el-table-column prop="qualCode" label="资质编号" :show-overflow-tooltip="true" width="160" style="width: 160px !important;"></el-table-column>
                <el-table-column prop="issueOrg" label="发证机构" :show-overflow-tooltip="true" width="200" style="width: 200px !important;"></el-table-column>
                <el-table-column prop="validStart" label="有效期开始" :show-overflow-tooltip="true" width="120" style="width: 120px !important;"></el-table-column>
                <el-table-column prop="validEnd" label="有效期结束" :show-overflow-tooltip="true" width="120" style="width: 120px !important;">
                    <template v-slot="scope">
            <span :style="{color: new Date(scope.row.validEnd) < new Date() ? 'red' : 'black'}">
              {{scope.row.validEnd}}
              <el-tag v-if="new Date(scope.row.validEnd) < new Date()" size="mini" type="danger" style="margin-left: 5px;">已过期</el-tag>
            </span>
                    </template>
                </el-table-column>
                <!-- 右侧列严格收窄，避免留白 -->
                <el-table-column prop="qualFileUrl" label="资质文件" :show-overflow-tooltip="true" width="100" style="width: 100px !important;">
                    <template v-slot="scope">
                        <el-link v-if="scope.row.qualFileUrl" :href="scope.row.qualFileUrl" target="_blank" :underline="false">预览</el-link>
                        <span v-else>无</span>
                    </template>
                </el-table-column>
            </el-table>

            <!-- 分页栏：居中显示，和整体布局统一 -->
            <div style="margin: 15px 0; display: flex; justify-content: center; align-items: center;">
                <el-pagination
                    background
                    @size-change="handleSizeChange"
                    @current-change="handleCurrentChange"
                    :current-page="pageNum"
                    :page-sizes="[5, 10, 20, 50]"
                    :page-size="pageSize"
                    layout="total, sizes, prev, pager, next, jumper"
                    :total="total"
                ></el-pagination>
            </div>
        </el-card>
    </div>
</template>

<script>
export default {
    name: "Qualifications",
    data() {
        return {
            tableData: [],
            pageNum: 1,
            pageSize: 10,
            medicineName: '',
            qualType: '',
            total: 0
        }
    },
    created() {
        this.load()
    },
    methods: {
        load(pageNum) {
            if (pageNum) this.pageNum = pageNum
            this.$request.get('/qualification/selectPage', {
                params: {
                    pageNum: this.pageNum,
                    pageSize: this.pageSize,
                    medicineName: this.medicineName,
                    qualType: this.qualType,
                }
            }).then(res => {
                this.tableData = res.data?.records || []
                this.total = res.data?.total || 0
            })
        },
        reset() {
            this.medicineName = ''
            this.qualType = ''
            this.load(1)
        },
        handleCurrentChange(pageNum) {
            this.pageNum = pageNum
            this.load()
        },
        handleSizeChange(pageSize) {
            this.pageSize = pageSize
            this.load(1)
        },
    },
}
</script>

<style scoped>
/* 强制表格样式生效，避免全局覆盖 */
::v-deep .el-table {
    width: 100% !important;
}
::v-deep .el-table__header,
::v-deep .el-table__body {
    width: 100% !important;
}
::v-deep .el-table .cell {
    font-size: 14px;
    padding: 8px 6px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}

/* Vue3 兼容写法（如果Vue2无效，取消注释） */
/* :deep(.el-table) {
  width: 100% !important;
}
:deep(.el-table__header),
:deep(.el-table__body) {
  width: 100% !important;
}
:deep(.el-table .cell) {
  font-size: 14px;
  padding: 8px 6px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
} */
</style>