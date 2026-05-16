package com.community.points.storage;

import com.community.points.entity.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryStorage {
    public static final Map<String, Resident> RESIDENTS = new ConcurrentHashMap<>();
    public static final Map<String, PointRecord> POINT_RECORDS = new ConcurrentHashMap<>();
    public static final Map<String, Activity> ACTIVITIES = new ConcurrentHashMap<>();
    public static final Map<String, ExchangeProduct> EXCHANGE_PRODUCTS = new ConcurrentHashMap<>();
    public static final Map<String, ExchangeOrder> EXCHANGE_ORDERS = new ConcurrentHashMap<>();
    public static final Map<String, AuditItem> AUDIT_ITEMS = new ConcurrentHashMap<>();
    public static final Map<String, Appeal> APPEALS = new ConcurrentHashMap<>();
    public static final Map<String, LevelConfig> LEVEL_CONFIGS = new ConcurrentHashMap<>();
    public static final Map<String, CommunityResource> RESOURCES = new ConcurrentHashMap<>();
    public static final Map<String, ResourceBooking> RESOURCE_BOOKINGS = new ConcurrentHashMap<>();

    static {
        initLevelConfigs();
        initSampleData();
    }

    private static void initLevelConfigs() {
        LevelConfig bronze = new LevelConfig();
        bronze.setLevel("BRONZE");
        bronze.setName("铜牌会员");
        bronze.setMinPoints(0);
        bronze.setMaxPoints(999);
        bronze.setPrivileges(Arrays.asList("基础预约权限"));
        bronze.setBookingPriority(1);
        LEVEL_CONFIGS.put("BRONZE", bronze);

        LevelConfig silver = new LevelConfig();
        silver.setLevel("SILVER");
        silver.setName("银牌会员");
        silver.setMinPoints(1000);
        silver.setMaxPoints(2999);
        silver.setPrivileges(Arrays.asList("基础预约权限", "优先预约权限"));
        silver.setBookingPriority(2);
        LEVEL_CONFIGS.put("SILVER", silver);

        LevelConfig gold = new LevelConfig();
        gold.setLevel("GOLD");
        gold.setName("金牌会员");
        gold.setMinPoints(3000);
        gold.setMaxPoints(5999);
        gold.setPrivileges(Arrays.asList("基础预约权限", "优先预约权限", "专属活动权限"));
        gold.setBookingPriority(3);
        LEVEL_CONFIGS.put("GOLD", gold);

        LevelConfig platinum = new LevelConfig();
        platinum.setLevel("PLATINUM");
        platinum.setName("铂金会员");
        platinum.setMinPoints(6000);
        platinum.setMaxPoints(999999);
        platinum.setPrivileges(Arrays.asList("基础预约权限", "优先预约权限", "专属活动权限", "VIP通道"));
        platinum.setBookingPriority(4);
        LEVEL_CONFIGS.put("PLATINUM", platinum);
    }

    private static void initSampleData() {
        Resident resident1 = new Resident();
        resident1.setId("R001");
        resident1.setName("张三");
        resident1.setPhone("13800138001");
        resident1.setAddress("1号楼1单元101");
        resident1.setTotalPoints(5500);
        resident1.setAvailablePoints(5500);
        resident1.setLevel("GOLD");
        resident1.setRank(1);
        resident1.setCreatedAt(LocalDateTime.now());
        resident1.setUpdatedAt(LocalDateTime.now());
        resident1.setPrivileges(LEVEL_CONFIGS.get("GOLD").getPrivileges());
        RESIDENTS.put("R001", resident1);

        Resident resident2 = new Resident();
        resident2.setId("R002");
        resident2.setName("李四");
        resident2.setPhone("13800138002");
        resident2.setAddress("2号楼2单元202");
        resident2.setTotalPoints(2500);
        resident2.setAvailablePoints(2500);
        resident2.setLevel("SILVER");
        resident2.setRank(2);
        resident2.setCreatedAt(LocalDateTime.now());
        resident2.setUpdatedAt(LocalDateTime.now());
        resident2.setPrivileges(LEVEL_CONFIGS.get("SILVER").getPrivileges());
        RESIDENTS.put("R002", resident2);

        Resident resident3 = new Resident();
        resident3.setId("R003");
        resident3.setName("王五");
        resident3.setPhone("13800138003");
        resident3.setAddress("3号楼3单元303");
        resident3.setTotalPoints(800);
        resident3.setAvailablePoints(800);
        resident3.setLevel("BRONZE");
        resident3.setRank(3);
        resident3.setCreatedAt(LocalDateTime.now());
        resident3.setUpdatedAt(LocalDateTime.now());
        resident3.setPrivileges(LEVEL_CONFIGS.get("BRONZE").getPrivileges());
        RESIDENTS.put("R003", resident3);

        Activity activity1 = new Activity();
        activity1.setId("A001");
        activity1.setName("社区清洁日");
        activity1.setDescription("参与社区环境清洁活动");
        activity1.setPointsReward(50);
        activity1.setStartTime(LocalDateTime.now().plusDays(1));
        activity1.setEndTime(LocalDateTime.now().plusDays(1).plusHours(4));
        activity1.setStatus("ACTIVE");
        activity1.setMaxParticipants(50);
        activity1.setCurrentParticipants(10);
        ACTIVITIES.put("A001", activity1);

        Activity activity2 = new Activity();
        activity2.setId("A002");
        activity2.setName("敬老志愿服务");
        activity2.setDescription("探望社区孤寡老人");
        activity2.setPointsReward(100);
        activity2.setStartTime(LocalDateTime.now().plusDays(3));
        activity2.setEndTime(LocalDateTime.now().plusDays(3).plusHours(3));
        activity2.setStatus("ACTIVE");
        activity2.setMaxParticipants(20);
        activity2.setCurrentParticipants(5);
        ACTIVITIES.put("A002", activity2);

        ExchangeProduct product1 = new ExchangeProduct();
        product1.setId("P001");
        product1.setName("10斤大米");
        product1.setDescription("优质东北大米");
        product1.setPointsRequired(500);
        product1.setStock(100);
        product1.setLockedStock(0);
        product1.setStatus("AVAILABLE");
        EXCHANGE_PRODUCTS.put("P001", product1);

        ExchangeProduct product2 = new ExchangeProduct();
        product2.setId("P002");
        product2.setName("5升食用油");
        product2.setDescription("非转基因大豆油");
        product2.setPointsRequired(800);
        product2.setStock(50);
        product2.setLockedStock(0);
        product2.setStatus("AVAILABLE");
        EXCHANGE_PRODUCTS.put("P002", product2);

        ExchangeProduct product3 = new ExchangeProduct();
        product3.setId("P003");
        product3.setName("家政服务券");
        product3.setDescription("4小时家政服务");
        product3.setPointsRequired(1500);
        product3.setStock(30);
        product3.setLockedStock(0);
        product3.setStatus("AVAILABLE");
        EXCHANGE_PRODUCTS.put("P003", product3);

        CommunityResource resource1 = new CommunityResource();
        resource1.setId("RES001");
        resource1.setName("社区活动室");
        resource1.setType("ROOM");
        resource1.setDescription("可容纳50人的多功能活动室");
        resource1.setRequiresPriority(true);
        RESOURCES.put("RES001", resource1);

        CommunityResource resource2 = new CommunityResource();
        resource2.setId("RES002");
        resource2.setName("健身器材区");
        resource2.setType("FACILITY");
        resource2.setDescription("室外健身器材");
        resource2.setRequiresPriority(false);
        RESOURCES.put("RES002", resource2);
    }

    public static String generateId(String prefix) {
        return prefix + System.currentTimeMillis() + new Random().nextInt(1000);
    }
}
