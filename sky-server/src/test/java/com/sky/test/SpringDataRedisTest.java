package com.sky.test;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.connection.DataType;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.ZSetOperations;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

//@SpringBootTest
public class SpringDataRedisTest {

    //@Autowired
    private RedisTemplate redisTemplate;

    @Test
    public void testRedisTemplate() {
        System.out.println(redisTemplate);
        ValueOperations valueOperations = redisTemplate.opsForValue();
        HashOperations hashOperations = redisTemplate.opsForHash();
        ListOperations listOperations = redisTemplate.opsForList();
        SetOperations setOperations = redisTemplate.opsForSet();
        ZSetOperations zSetOperations = redisTemplate.opsForZSet();
    }
    @Test
    public void testString(){
redisTemplate.opsForValue().set("city","成都");
        String city =(String) redisTemplate.opsForValue().get("city");
        System.out.println(city);
        redisTemplate.opsForValue().set("code","123",3, TimeUnit.MINUTES);
        redisTemplate.opsForValue().setIfAbsent("lock","1");
        redisTemplate.opsForValue().setIfAbsent("lock","2");

    }
    @Test
    public void testHash(){
        HashOperations hashOperations = redisTemplate.opsForHash();
        hashOperations.put("100","name","tom");
        hashOperations.put("100","age","18");
        String name = (String) hashOperations.get("100", "name");
        System.out.println(name);
        Set keys = hashOperations.keys("100");
        System.out.println(keys);
        List values = hashOperations.values("100");
        System.out.println(values);
        hashOperations.delete("100","age");

    }

    @Test
    public void testList(){
        ListOperations listOperations = redisTemplate.opsForList();
        // 存储
        listOperations.leftPush("mylist", "a");
        listOperations.leftPushAll("mylist", "b", "c");
        // 取值
        List list = listOperations.range("mylist", 0, -1);
        System.out.println(list);
        // 获取长度
        Long size = listOperations.size("mylist");
        System.out.println(size);
        // 出队（从右边弹出）
        Object element = listOperations.rightPop("mylist");
        System.out.println(element);
    }

    @Test
    public void testSet(){
        SetOperations setOperations = redisTemplate.opsForSet();
        // 存储
        setOperations.add("set1", "a", "b", "c");
        setOperations.add("set2", "b", "c", "d");
        // 查询
        Set members = setOperations.members("set1");
        System.out.println(members);
        // 获取集合长度
        Long size = setOperations.size("set1");
        System.out.println(size);
        // 求交集
        Set intersect = setOperations.intersect("set1", "set2");
        System.out.println(intersect);
        // 求并集
        Set union = setOperations.union("set1", "set2");
        System.out.println(union);
        // 删除
        Long removed = setOperations.remove("set1", "a", "b");
        System.out.println(removed);
    }

    @Test
    public void testZSet(){
        ZSetOperations zSetOperations = redisTemplate.opsForZSet();
        // 存储（元素 + 分数）
        zSetOperations.add("myZSet", "a", 10.0);
        zSetOperations.add("myZSet", "b", 11.0);
        zSetOperations.add("myZSet", "c", 12.0);
        // 取值（按分数从小到大）
        Set range = zSetOperations.range("myZSet", 0, -1);
        System.out.println(range);
        // 获取长度
        Long size = zSetOperations.size("myZSet");
        System.out.println(size);
        // 修改分数
        zSetOperations.incrementScore("myZSet", "b", 20.0);
        // 删除
        Long removed = zSetOperations.remove("myZSet", "a", "b");
        System.out.println(removed);
    }

    /**
     * 通用操作，针对不同的数据类型都可以操作
     */
    @Test
    public void testCommon(){
        // 获取Redis中所有的key
        Set keys = redisTemplate.keys("*");
        System.out.println(keys);
        // 判断某个key是否存在
        Boolean itcast = redisTemplate.hasKey("itcast");
        System.out.println(itcast);
        // 删除指定key
        redisTemplate.delete("myHash");
        // 获取指定key对应的value的数据类型
        DataType type = redisTemplate.type("myList");
        System.out.println(type.name());
    }
}
