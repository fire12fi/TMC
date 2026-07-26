package com.example.springboot.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.example.springboot.entity.MedicineQualification;
import org.apache.ibatis.annotations.Param;

/**
 * 中药资质Mapper（和你的CollectMapper风格一致）
 */
public interface MedicineQualificationMapper extends BaseMapper<MedicineQualification> {

    // 扩展：根据中药ID查询资质（BaseMapper自带CRUD，此方法为业务扩展）
    IPage<MedicineQualification> selectByMedicineId(Page<MedicineQualification> page,
                                                    @Param("medicineId") Integer medicineId,
                                                    @Param("qualType") String qualType);
}