package com.sky.mapper;

import com.sky.entity.AddressBook;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AddressBookMapper {
    /**
     * 查询当前登录用户的所有地址信息
     * @param currentId
     * @return
     */
    List<AddressBook> selectAddressBookByUserId(Long currentId);

    /**
     * 新增地址
     * @param addressBook
     */
    void insertAddress(AddressBook addressBook);

    /**
     * 查询默认地址
     * @param userId
     * @return
     */
    AddressBook selectAddressBookDefaultByUserId(Long userId);

    /**
     * 根据id查询地址
     * @param id
     * @return
     */
    AddressBook selectAddressBookById(Long id);

    /**
     * 根据id修改地址
     * @param addressBook
     */
    void UpdateAddressBookById(AddressBook addressBook);

    /**
     * 根据id删除地址
     * @param id
     */
    void DeleteAddressBookById(Long id);

    /**
     * 根据id修改默认地址信息
     *
     * @param id
     * @param defaultStatus
     */
    void updateAddressBookDefault(Long id, Integer defaultStatus);
}
