package com.neusoft.NursingHome.dao;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.neusoft.NursingHome.po.BedInformation;

@Mapper
public interface BedInformationDao extends BaseMapper<BedInformation> {
	/**
     * 返回床位总数
     */
    @Select("select count(*) from bedinformation")
    Integer countAll();

    /**
     * 返回空闲床位总数（状态=0）
     */
    @Select("select count(*) from bedinformation where status = 0")
    Integer countFree();

    /**
     * 返回占用床位总数（状态=2）
     */
    @Select("select count(*) from bedinformation where status = 2")
    Integer countBusy();

    /**
     * 返回外出床位总数（状态=1）
     */
    @Select("select count(*) from bedinformation where status = 1")
    Integer countOut();

    /**
     * 返回所有楼层（去重）
     */
    @Select("select distinct(floor) from bedinformation")
    List<String> getFloors();

    /**
     * 返回指定楼层下的所有房间（去重）
     * floor 楼层号
     */
    @Select("select distinct(room) from bedinformation where floor = #{floor}")
    List<String> getRoomsByFloor(String floor);

    /**
     * 返回指定房间下的所有床位信息
     * room 房间号
     */
    @Select("select * from bedinformation where room = #{room}")
    @Results({
            @Result(property = "bedId", column = "bed_id")}
            )
    List<BedInformation> getBedsByRoom(String room);


    /**
     * 更新床位状态
     * @param bedId 床位ID
     * @param status 新状态（0:空闲 1:外出 2：有人）
     */
    @Update("update bedinformation set status = #{status} WHERE bed_id = #{bedId}")
    int updateBedStatus(Integer bedId, Byte status);
    
    @Select("SELECT * FROM bedinformation WHERE bed_id = #{bedId}")
    BedInformation getBedInfoById(Integer bedId);
    
    @Select("SELECT * FROM bedinformation WHERE number = #{number}")
    BedInformation getBedInfoByRoom(String number);
    
    @Update("UPDATE bedinformation SET status = 0 WHERE bed_id = #{bedId}")
    int updateStatus(@Param("bedId") Integer bedId);
    
    @Select("SELECT " +
            "SUM(CASE WHEN status = 0 THEN 1 ELSE 0 END) AS free, " +
            "SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) AS status_out,"+
            "SUM(CASE WHEN status = 2 THEN 1 ELSE 0 END) AS busy " +
            "FROM bedinformation WHERE floor = #{floor}")
    Map<String, String> getStatusByFloor(String floor);
    
    @Select("SELECT COUNT(*) FROM bedinformation")
    Long countAllBeds();

}
