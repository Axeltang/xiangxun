package com.xiangxun.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xiangxun.entity.ScenePattern;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

/**
 * 场景模式Mapper接口
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Mapper
public interface ScenePatternMapper extends BaseMapper<ScenePattern> {

    /**
     * 查询场景参数的原始JSON字符串
     * @param id 场景ID
     * @return 包含parameters字段的Map
     */
    @Select("SELECT parameters FROM scene_pattern WHERE id = #{id}")
    Map<String, Object> selectParametersById(Long id);
}
