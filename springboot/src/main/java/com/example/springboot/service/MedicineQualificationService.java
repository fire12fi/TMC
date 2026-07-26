package com.example.springboot.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.MedicineQualification;

import java.util.List;

/**
 * 中药资质Service接口（和IUserService风格完全一致）
 */
public interface MedicineQualificationService extends IService<MedicineQualification> {

    /**
     * 根据中药ID查询资质列表
     */
    List<MedicineQualification> selectByMedicineId(Integer medicineId);

    /**
     * 分页查询资质（带筛选条件）
     */
  //  IPage<MedicineQualification> selectPage(Integer pageNum, Integer pageSize, Integer medicineId, String qualType);

    IPage<MedicineQualification> selectPage(Integer pageNum, Integer pageSize, String medicineName, String qualType);

    /**
     * 重写save方法（自定义新增逻辑，和UserService一致）
     */
    @Override
    boolean save(MedicineQualification entity);
}
