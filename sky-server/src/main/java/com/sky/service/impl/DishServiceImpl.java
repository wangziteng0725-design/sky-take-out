package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishMapper;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class DishServiceImpl implements DishService {
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;
    @Autowired
    private SetmealDishMapper setmealDishMapper;
   @Transactional
    public void saveWithFlavor(DishDTO dishDTO) {
    Dish dish=new Dish();
       BeanUtils.copyProperties(dishDTO,dish);
       dishMapper.insert(dish);
       Long dishId = dish.getId();
       List<DishFlavor>flavors=dishDTO.getFlavors();
       if(flavors!=null&& flavors.size()>0){
           flavors.forEach(dishFlavor -> {dishFlavor.setDishId(dishId);});
         dishFlavorMapper.insertBatch(flavors);

    }
   }

    @Override
    public PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO) {
        PageHelper.startPage(dishPageQueryDTO.getPage(),dishPageQueryDTO.getPageSize());
        Page<DishVO> page=dishMapper.pageQuery(dishPageQueryDTO);
       return new PageResult(page.getTotal(),page.getResult());
    }

    @Override
    @Transactional
    public void deleteBatch(List<Long> ids) {
        // 0. 空集合直接返回：否则会拼出 where id in () 的非法 SQL
        if (ids == null || ids.isEmpty()) {
            return;
        }

        // 1. 一次查出这批菜品（原来是 for 循环里逐个 getById，10 个菜 = 10 次查询）
        List<Dish> dishes = dishMapper.getByIds(ids);

        // 2. 起售中的不能删
        for (Dish dish : dishes) {
            if (StatusConstant.ENABLE.equals(dish.getStatus())) {
                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }
        }

        // 3. 被套餐关联的不能删
        List<Long> setmealIds = setmealDishMapper.getSetmealIdsByDishId(ids);
        if (setmealIds != null && !setmealIds.isEmpty()) {
            throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
        }

        // 4. 先删口味再删菜品，两条批量 SQL 结束（原实现漏了口味表，会留脏数据）
        dishFlavorMapper.deleteByDishIds(ids);
        dishMapper.deleteByIds(ids);
    }

    @Override
    public DishVO getByIdWithFlavor(Long id) {
       Dish dish=dishMapper.getById(id);
       List<DishFlavor> dishFlavors=dishFlavorMapper.getByDishId(id);
       DishVO dishVO=new DishVO();
       BeanUtils.copyProperties(dish,dishVO);
       dishVO.setFlavors(dishFlavors);
        return dishVO;
    }

    @Override
    public void updateWithFlavors(DishDTO dishDTO) {
       Dish dish=new Dish();
       BeanUtils.copyProperties(dishDTO,dish);
       dishMapper.update(dish);
       dishFlavorMapper.deleteByDishId(dishDTO.getId());
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && !flavors.isEmpty()) {
            flavors.forEach(f -> f.setDishId(dishDTO.getId()));
            dishFlavorMapper.insertBatch(flavors);
        }

    }
}
