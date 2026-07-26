package com.example.springboot.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.MedicineQualification;
import com.example.springboot.entity.vo.ChineseMedicineVO;
import com.example.springboot.mapper.MedicineQualificationMapper;
import com.example.springboot.service.ChineseMedicineService;
import com.example.springboot.service.MedicineQualificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 中药资质Service实现类（和UserServiceImpl风格完全一致）
 */
@Service
public class MedicineQualificationServiceImpl
        extends ServiceImpl<MedicineQualificationMapper, MedicineQualification>
        implements MedicineQualificationService {

    // 和你的UserServiceImpl一致，Autowired注入Mapper
    @Autowired
    private MedicineQualificationMapper qualificationMapper;
    @Autowired
    private ChineseMedicineService chineseMedicineService;

    /**
     * 根据中药ID查询资质列表（模仿UserService的查询逻辑）
     */
    @Override
    public List<MedicineQualification> selectByMedicineId(Integer medicineId) {
        // 模仿你的QueryWrapper写法
        QueryWrapper<MedicineQualification> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("medicine_id", medicineId); // eq => where medicine_id = #{medicineId}
        // 复用ServiceImpl的list方法（底层调用BaseMapper.selectList）
        return list(queryWrapper);
    }

    /**
     * 分页查询资质（带筛选：按中药名称 + 资质类型，补充 medicineName）
     */
    @Override
    public IPage<MedicineQualification> selectPage(Integer pageNum, Integer pageSize, String medicineName, String qualType) {
        // 初始化分页对象
        Page<MedicineQualification> page = new Page<>(pageNum, pageSize);

        // 构建查询条件
        QueryWrapper<MedicineQualification> queryWrapper = new QueryWrapper<>();

        // 1. 如果传入了中药名称，先查询对应的中药ID列表，再筛选资质
        Set<Integer> targetMedicineIds = new HashSet<>();
        if (StringUtils.hasLength(medicineName)) {
            // 步骤1：根据中药名称模糊查询所有匹配的中药数据
            // 这里调用ChineseMedicineService的分页方法（pageNum=1, pageSize=1000 覆盖大部分场景）
            IPage<ChineseMedicineVO> medicinePage = chineseMedicineService.selectPage(1, 1000, medicineName);
            // 提取匹配的中药ID
            targetMedicineIds = medicinePage.getRecords().stream()
                    .map(ChineseMedicineVO::getId) // 假设VO类的ID字段是getId()，如果是实体类则对应ChineseMedicine::getId
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            // 如果根据名称没查到对应的中药ID，直接返回空分页结果（避免无效查询）
            if (targetMedicineIds.isEmpty()) {
                return page;
            }
            // 条件：资质表的medicine_id 在匹配的中药ID列表中
            queryWrapper.in("medicine_id", targetMedicineIds);
        }

        // 2. 资质类型筛选（原有逻辑保留）
        if (StringUtils.hasLength(qualType)) {
            queryWrapper.like("qual_type", qualType);
        }

        // 3. 查出资质分页数据
        IPage<MedicineQualification> resultPage = page(page, queryWrapper);

        // 如果没有记录，直接返回
        if (resultPage.getRecords().isEmpty()) {
            return resultPage;
        }

        // 4. 提取所有资质中的medicineId，批量查询中药名称（原有补充逻辑保留）
        Set<Integer> medicineIds = resultPage.getRecords().stream()
                .map(MedicineQualification::getMedicineId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 调用ChineseMedicineService的方法获取ID->名称的映射
        Map<Integer, String> medicineNameMap = chineseMedicineService.getMedicineNamesByIds(medicineIds);

        // 填充medicineName字段（返回给前端展示）
        for (MedicineQualification qual : resultPage.getRecords()) {
            Integer mid = qual.getMedicineId();
            if (mid != null) {
                qual.setMedicineName(medicineNameMap.getOrDefault(mid, "未知中药"));
            } else {
                qual.setMedicineName("无ID");
            }
        }

        return resultPage;
    }
    /**
     * 重写save方法（自定义新增逻辑，和UserServiceImpl的save风格一致）
     */
    @Override
    public boolean save(MedicineQualification entity) {
        // 自定义默认值（模仿你的UserService设置默认密码/角色的逻辑）
        if (!StringUtils.hasLength(entity.getCreateDate())) {
            // 自动填充当前日期（格式：YYYY-MM-DD）
            entity.setCreateDate(new Date().toString().substring(0, 10));
        }
        if (entity.getUserId() == null || entity.getUserId() == 0) {
            // 默认录入人ID为1（管理员）
            entity.setUserId(1);
        }
        // 调用父类的save方法完成新增
        return super.save(entity);
    }
}