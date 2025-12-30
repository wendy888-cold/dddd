package com.medicine.vo;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 菜单视图对象
 */
@Data
public class MenuVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long parentId;
    private String menuName;
    private String menuType;
    private String path;
    private String component;
    private String perms;
    private String icon;
    private Integer sortOrder;
    private List<MenuVO> children;
}


