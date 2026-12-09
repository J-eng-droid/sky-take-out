package com.sky.service;


import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.result.PageResult;



public interface SetmealService {


    void addSetmealWithDishes(SetmealDTO setmealDTO);




    PageResult page(SetmealPageQueryDTO setmealPageQueryDTO);
}
