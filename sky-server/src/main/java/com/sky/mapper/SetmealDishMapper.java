package com.sky.mapper;

import com.sky.entity.SetmealDish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SetmealDishMapper {


    List<Long> getSetmealIdsByDishIds(List<Long>dishIds);



    void addSetmealDish(SetmealDish setmealDish);


    /**
     * 批量插入套餐与菜品的关联关系
     * @param setmealDishes
     */
    void addSetmealDishes(@Param("setmealDishes") List<SetmealDish> setmealDishes);


    /**
     * 根据套餐id查询套餐菜品关系
     * @param setmealId
     * @return
     */
    List<SetmealDish> getById(Long setmealId);

    void deleteById(Long id);
}
