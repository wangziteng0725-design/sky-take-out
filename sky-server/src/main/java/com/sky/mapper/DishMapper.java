package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.Autofill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishMapper {

    /**
     * 根据分类id查询菜品数量
     * @param categoryId
     * @return
     */
    @Select("select count(id) from dish where category_id = #{categoryId}")
    Integer countByCategoryId(Long categoryId);
@Autofill(value = OperationType.INSERT )
    void insert(Dish dish);

    Page<DishVO> pageQuery(DishPageQueryDTO dishPageQueryDTO);

   @Select("select * from dish where id = #{id}")
    Dish getById(Long id);
@Delete("delete from dish where id = #{id}")
    void deleteById(Long id);


    /**
     * 根据 id 集合批量查询菜品（替代删除前的循环单查）
     */
    List<Dish> getByIds(@Param("ids") List<Long> ids);

    /**
     * 根据 id 集合批量删除菜品
     */
    void deleteByIds(@Param("ids") List<Long> ids);
@Autofill(value = OperationType.UPDATE)
    void update(Dish dish);
}
