<template>
    <div>
        <el-card>
            <div style="margin-bottom: 10px">
                <el-input style="width: 200px;margin: 0 5px" placeholder="查询中药名称..." v-model="name"></el-input>
                <el-button type="success" plain @click="load(1)">查询</el-button>
                <el-button type="info" plain @click="reset">重置</el-button>
                <el-button type="primary" plain @click="handleAdd">新增中药</el-button>
            </div>
            <el-table :data="tableData" stripe>
                <el-table-column prop="id" label="序号" width="70" align="center" >
                    <template slot-scope='scope'>
                        <span>{{ (pageNum - 1) * pageSize + (scope.$index + 1) }}</span>
                    </template>
                </el-table-column>
                <el-table-column align="center" prop="name" label="中药名称" :show-overflow-tooltip="true"></el-table-column>
                <el-table-column align="center" prop="typeName" label="中药分类"></el-table-column>
                <el-table-column align="center" prop="effect" label="功效主治" :show-overflow-tooltip="true"></el-table-column>
                <el-table-column align="center" prop="content" label="详细介绍">
                    <template slot-scope="scope">
                        <el-button plain type="success" @click="view(scope.row)" size="mini">预览</el-button>
                    </template>
                </el-table-column>
                <el-table-column align="center" prop="cover" label="药材图片">
                    <template v-slot="scope">
                        <el-image style="width: 50px; height: 50px" :src="scope.row.cover" :preview-src-list="[scope.row.cover]"></el-image>
                    </template>
                </el-table-column>
                <el-table-column align="center" prop="price" label="单价(元/克)"></el-table-column>
                <el-table-column align="center" prop="store" label="库存(克)"></el-table-column>
                <el-table-column align="center" prop="origin" label="产地" :show-overflow-tooltip="true"></el-table-column>
                <el-table-column align="center" prop="createDate" label="录入日期" :show-overflow-tooltip="true"></el-table-column>
                <el-table-column align="center" prop="state" label="药材状态"></el-table-column>
                <el-table-column align="center" prop="sales" label="销量(克)"></el-table-column>
                <el-table-column label="操作" width="240" align="center">
                    <template slot-scope="scope">
                        <el-button plain type="success" @click="detail(scope.row)" size="mini">详情</el-button>
                        <el-button plain type="primary" @click="handleEdit(scope.row)" size="mini">编辑</el-button>
                        <el-button plain type="danger" size="mini" @click=del(scope.row.id)>删除</el-button>
                    </template>
                </el-table-column>
            </el-table>

            <div style="margin: 10px 0">
                <el-pagination
                    style="padding: 0"
                    background
                    layout="total, prev, pager, next"
                    @current-change="handleCurrentChange"
                    :current-page="pageNum"
                    :page-size="pageSize"
                    :total="total">
                </el-pagination>
            </div>
        </el-card>

        <!-- 新增/编辑中药弹窗 -->
        <el-dialog title="中药信息" :visible.sync="dialogFormVisible" width="50%" :close-on-click-modal="false">
            <el-form label-width="100px" style="padding-right: 40px" :model="form" :rules="rules" ref="ruleForm">
                <el-form-item prop="name" label="中药名称">
                    <el-input v-model="form.name" autocomplete="off"></el-input>
                </el-form-item>
                <el-form-item prop="effect" label="功效主治">
                    <el-input type="textarea" v-model="form.effect" autocomplete="off"></el-input>
                </el-form-item>
                <el-form-item prop="content" label="详细介绍">
                    <div id="editor"></div>
                </el-form-item>

                <!-- ========== 核心修改：参考咨询模块的Base64上传方式 ========== -->
                <el-form-item prop="cover" label="药材图片">
                    <el-upload
                        :auto-upload="false"
                        :file-list="fileList"
                        :on-change="handleImgChange"
                        accept="image/*"
                        list-type="picture-card"
                        :limit="1"
                    >
                        <i class="el-icon-plus"></i>
                    </el-upload>
                    <!-- 图片预览 -->
                    <el-image
                        v-if="form.cover"
                        style="width: 100px; height: 100px; margin-top: 10px;"
                        :src="form.cover"
                        :preview-src-list="[form.cover]"
                        alt="药材图片"
                    ></el-image>
                </el-form-item>

                <el-form-item prop="price" label="单价(元/克)">
                    <el-input v-model="form.price" autocomplete="off"></el-input>
                </el-form-item>
                <el-form-item prop="store" label="库存(克)">
                    <el-input v-model="form.store" autocomplete="off"></el-input>
                </el-form-item>
                <el-form-item prop="origin" label="产地">
                    <el-input v-model="form.origin" placeholder="如：云南文山、甘肃陇西" autocomplete="off"></el-input>
                </el-form-item>
                <el-form-item prop="createDate" label="录入日期">
                    <el-date-picker style='width:100%' v-model="form.createDate" type="date" value-format="yyyy-MM-dd" placeholder="选择日期"></el-date-picker>
                </el-form-item>
                <el-form-item prop="typeId" label="中药分类">
                    <el-select v-model="form.typeId" placeholder="请选择分类">
                        <el-option v-for="item in types" :key="item.id" :label="item.name" :value="item.id"></el-option>
                    </el-select>
                </el-form-item>
                <el-form-item prop="state" label="药材状态">
                    <el-radio-group v-model="form.state" size="small">
                        <el-radio-button label="正品"></el-radio-button>
                        <el-radio-button label="炮制后"></el-radio-button>
                        <el-radio-button label="生品"></el-radio-button>
                        <el-radio-button label="次品"></el-radio-button>
                    </el-radio-group>
                </el-form-item>
            </el-form>
            <div slot="footer" class="dialog-footer">
                <el-button @click="dialogFormVisible = false">取 消</el-button>
                <el-button type="primary" @click="save">确 定</el-button>
            </div>
        </el-dialog>

        <!-- 中药详情抽屉 -->
        <el-drawer :visible.sync="drawerFormVisible" title="中药详情" :with-header="false">
            <div class="drawer-header">
                <span class="drawer-title">中药详情</span>
                <div class="drawer-actions">
                    <el-tooltip placement="top" :content="isFullscreen ? '退出全屏' : '全屏'">
                        <el-button icon="el-icon-full-screen" size="mini" circle @click="toggleFullscreen"/>
                    </el-tooltip>
                    <el-button icon="el-icon-close" size="mini" circle @click="drawerFormVisible = false"/>
                </div>
            </div>

            <div class="drawer-content" ref="drawerContent">
                <el-form label-width="100px" style="padding-right: 40px" :model="form">
                    <el-form-item prop="name" label="中药名称">
                        <div>{{form.name}}</div>
                    </el-form-item>
                    <el-form-item prop="typeId" label="中药分类">
                        <div>{{form.typeName}}</div>
                    </el-form-item>
                    <el-form-item prop="effect" label="功效主治">
                        <div>{{form.effect}}</div>
                    </el-form-item>
                    <el-form-item prop="content" label="详细介绍">
                        <div class="w-e-text" v-html="form.content"></div>
                    </el-form-item>
                    <el-form-item prop="origin" label="产地">
                        <div>{{form.origin}}</div>
                    </el-form-item>
                    <el-form-item prop="cover" label="药材图片">
                        <div>
                            <el-image style="width: 50px; height: 50px" :src="form.cover" :preview-src-list="[form.cover]"></el-image>
                        </div>
                    </el-form-item>
                    <el-form-item prop="price" label="单价(元/克)">
                        <div>{{form.price}}</div>
                    </el-form-item>
                    <el-form-item prop="store" label="库存(克)">
                        <div>{{form.store}}</div>
                    </el-form-item>
                    <el-form-item prop="createDate" label="录入日期">
                        <div>{{form.createDate}}</div>
                    </el-form-item>
                    <el-form-item prop="state" label="药材状态">
                        <div>{{form.state}}</div>
                    </el-form-item>
                    <el-form-item prop="sales" label="销量(克)">
                        <div>{{form.sales}}</div>
                    </el-form-item>
                </el-form>
            </div>

            <div class="drawer-footer">
                <el-button @click="drawerFormVisible = false">关闭</el-button>
            </div>
        </el-drawer>

        <!-- 富文本预览弹窗 -->
        <el-dialog title="中药详细介绍预览" :visible.sync="dialogWangeditorVisible" width="60%">
            <div v-html="content"></div>
        </el-dialog>
    </div>
</template>

<script>
import E from "wangeditor"
export default {
    name: "goods",
    data() {
        return {
            tableData: [],
            total: 0,
            pageNum: 1,
            pageSize: 10,
            name: "",
            form: {},
            dialogFormVisible: false,
            drawerFormVisible: false,
            user: localStorage.getItem("user") ? JSON.parse(localStorage.getItem("user")) : {},
            rules: {
                name: [
                    { required: true, message: '请输入中药名称', trigger: 'blur'}
                ],
                effect: [
                    { required: true, message: '请输入功效主治', trigger: 'blur'}
                ],
                origin: [
                    { required: true, message: '请输入产地', trigger: 'blur'}
                ]
            },
            isFullscreen: false,
            drawerWidth: '50%',
            drawerPosition: 'right',
            originalWidth: '50%',
            originalPosition: 'right',
            editor: null,
            dialogWangeditorVisible: false,
            content: '',
            types: [],
            fileList: [] // 图片上传文件列表（参考咨询模块）
        }
    },
    created() {
        this.loadType()
        this.load()
    },
    methods: {
        setEditor() {
            this.$nextTick(() => {
                if (this.editor) {
                    this.destroyEditor();
                    this.editor = null;
                }
                this.editor = new E(`#editor`);
                this.editor.config.uploadImgHeaders = {token: this.user.token};
                this.editor.config.uploadImgServer = 'http://localhost:9999/file/editor/upload';
                this.editor.config.uploadFileName = 'file';
                this.editor.config.uploadVideoHeaders = {token: this.user.token};
                this.editor.config.uploadVideoServer = 'http://localhost:9999/file/editor/uploadVideo';
                this.editor.config.uploadVideoName = 'file';
                this.editor.create();
            });
        },

        // ========== 新增：参考咨询模块的图片变更处理（转Base64） ==========
        handleImgChange(file) {
            this.fileList = [file]; // 限制只上传一张
            // 将图片转为Base64格式（永久有效，避免临时链接失效）
            let reader = new FileReader();
            reader.readAsDataURL(file.raw);
            reader.onload = () => {
                this.form.cover = reader.result; // 把Base64字符串赋值给表单
            };
        },

        destroyEditor() {
            this.editor.destroy()
            this.editor = null
        },
        view(row) {
            this.content = row.content
            this.dialogWangeditorVisible = true
        },
        load() {
            this.$request.get("/goods/selectPage", {
                params: {
                    pageNum: this.pageNum,
                    pageSize: this.pageSize,
                    name: this.name,
                }
            }).then(res => {
                this.tableData = res.data?.records
                this.total = res.data?.total
            })
        },
        loadType(){
            this.$request.get("/type/selectAll").then(res => {
                this.types = res.data
            })
        },
        save() {
            this.$refs['ruleForm'].validate((valid) => {
                if (valid) {
                  //  this.form.content = this.editor.txt.html()
                    this.form.content = this.editor.txt.text()
                    this.$request({
                        method: this.form.id ? 'PUT' : 'POST',
                        url: this.form.id ? '/goods/update' : '/goods/add',
                        data: this.form
                    }).then(res => {
                        if (res.code === '200') {
                            this.$notify.success({title: '成功', message: '中药操作成功', showClose: false, duration: 2000});
                            this.dialogFormVisible = false
                            this.load()
                        } else {
                            this.$notify.error({title: '失败', message: res.msg, showClose: false, duration: 2000});
                        }
                    })
                }
            })
        },
        handleAdd() {
            this.dialogFormVisible = true
            this.form = {}
            this.fileList = [] // 清空上传列表
            this.$nextTick(() => {
                this.$nextTick(() => {
                    this.setEditor()
                })
            })
        },
        handleEdit(row) {
            this.form = JSON.parse(JSON.stringify(row))
            this.dialogFormVisible = true
            // 回显图片文件列表
            this.fileList = row.cover ? [{ name: '药材图片', url: row.cover }] : []
            this.$nextTick(() => {
                this.$nextTick(() => {
                    this.setEditor()
                    setTimeout(() => {
                        this.editor.txt.html(row.content)
                    }, 0)
                })
            })
        },
        detail(row) {
            this.form = JSON.parse(JSON.stringify(row))
            this.drawerFormVisible = true
        },
        del(id) {
            this.$confirm('您确认删除该中药数据吗？', '确认删除', {type: "warning"}).then(response => {
                this.$request.delete("/goods/delete?id=" + id).then(res => {
                    if (res.code === '200') {
                        this.$notify.success({title: '成功', message: '中药删除成功', showClose: false, duration: 2000});
                        this.load()
                    } else {
                        this.$notify.error({title: '失败', message: res.msg, showClose: false, duration: 2000});
                    }
                })
            }).catch(() => {})
        },
        reset() {
            this.name = ""
            this.load()
        },
        handleCurrentChange(pageNum) {
            this.pageNum = pageNum
            this.load()
        },
        handleFullscreenChange() {
            if (!document.fullscreenElement && this.isFullscreen) {
                this.isFullscreen = false;
                this.drawerWidth = this.originalWidth;
                this.drawerPosition = this.originalPosition;
            }
        },
        toggleFullscreen() {
            if (!this.isFullscreen) {
                this.originalWidth = this.drawerWidth;
                this.originalPosition = this.drawerPosition;
                this.isFullscreen = true;
                this.drawerWidth = '100%';
                this.drawerPosition = 'bottom';
                this.$nextTick(() => {
                    this.requestFullscreen(this.$refs.drawerContent);
                });
            } else {
                this.isFullscreen = false;
                this.drawerWidth = this.originalWidth;
                this.drawerPosition = this.originalPosition;
                this.exitFullscreen();
            }
        },
        requestFullscreen(element) {
            if (element.requestFullscreen) {
                element.requestFullscreen();
            } else if (element.webkitRequestFullscreen) {
                element.webkitRequestFullscreen();
            } else if (element.mozRequestFullScreen) {
                element.mozRequestFullScreen();
            } else if (element.msRequestFullscreen) {
                element.msRequestFullscreen();
            }
        },
        exitFullscreen() {
            if (document.exitFullscreen) {
                document.exitFullscreen();
            } else if (document.webkitExitFullscreen) {
                document.webkitExitFullscreen();
            } else if (document.mozCancelFullScreen) {
                document.mozCancelFullScreen();
            } else if (document.msExitFullscreen) {
                document.msExitFullscreen();
            }
        }
    },
    mounted() {
        document.addEventListener('fullscreenchange', this.handleFullscreenChange);
        document.addEventListener('webkitfullscreenchange', this.handleFullscreenChange);
        document.addEventListener('mozfullscreenchange', this.handleFullscreenChange);
        document.addEventListener('MSFullscreenChange', this.handleFullscreenChange);
    },
    beforeDestroy() {
        document.removeEventListener('fullscreenchange', this.handleFullscreenChange);
        document.removeEventListener('webkitfullscreenchange', this.handleFullscreenChange);
        document.removeEventListener('mozfullscreenchange', this.handleFullscreenChange);
        document.removeEventListener('MSFullscreenChange', this.handleFullscreenChange);
        this.destroyEditor()
    },
}
</script>

<style scoped>
.w-e-text {
    line-height: 1.6;
    font-size: 14px;
}
.avatar-uploader {
    width: 100px;
    height: 100px;
}
.avatar-uploader .el-upload {
    width: 100%;
    height: 100%;
    line-height: 100px;
    text-align: center;
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
}
.avatar-uploader-icon {
    font-size: 28px;
    color: #8c939d;
}
</style>