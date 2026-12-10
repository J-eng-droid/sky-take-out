package com.sky.controller.user;


import com.sky.constant.StatusConstant;
import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

@RestController("userShopController")
@RequestMapping("/user/shop")
@Api(tags = "店铺相关接口")
@Slf4j
public class ShopController {

    public static final String KEY = "SHOP_STATUS";


    @Autowired
    private RedisTemplate redisTemplate;



    @GetMapping("/status")
    @ApiOperation("获取店铺营业状态")
    public Result<Integer> getStatus(){
        Integer shopStatus = (Integer) redisTemplate.opsForValue().get(KEY);
        // Redis 中还没有营业状态时默认为打烊，避免 Integer 拆箱 NPE
        if (shopStatus == null) {
            shopStatus = StatusConstant.DISABLE;
        }
        log.info("获取店铺营业状态为 {}", shopStatus == 1 ? "营业中" : "打烊中");

        return Result.success(shopStatus);
    }


}
