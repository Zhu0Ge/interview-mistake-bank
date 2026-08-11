package com.example.bank.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_module")
public class Module {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private Integer sort;

    private LocalDateTime createdAt;

    @TableLogic
    private Integer deleted;
}
