package com.team9.fitness.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import com.team9.fitness.entity.User;
import com.team9.fitness.entity.UserProfile;
import com.team9.fitness.entity.ExerciseRecord;
import com.team9.fitness.entity.DietRecord;
import com.team9.fitness.entity.CommunityPost;
import com.team9.fitness.entity.PostComment;
import com.team9.fitness.entity.FoodInfo;
import com.team9.fitness.entity.ExerciseInfo;
import com.team9.fitness.mapper.UserMapper;
import com.team9.fitness.mapper.UserProfileMapper;
import com.team9.fitness.mapper.ExerciseRecordMapper;
import com.team9.fitness.mapper.ExerciseInfoMapper;
import com.team9.fitness.mapper.DietRecordMapper;
import com.team9.fitness.mapper.FoodInfoMapper;
import com.team9.fitness.mapper.CommunityPostMapper;
import com.team9.fitness.mapper.PostCommentMapper;
import org.springframework.util.StringUtils;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.HashMap;

/**
 * ZRDDS数据监听器
 * 负责接收和处理四种主题的数据：
 * 1. User/Action - 用户行为数据（登录、注册、操作等）
 * 2. Exercise/Data - 运动数据（开始运动、结束运动、实时数据等）
 * 3. Diet/Record - 饮食记录数据（添加食物、营养分析等）
 * 4. Community/Activity - 社区活动数据（发帖、评论等）
 */
@Service
public class ZRDDSDataListener {

    private static final Logger log = LoggerFactory.getLogger(ZRDDSDataListener.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserProfileMapper userProfileMapper;

    @Autowired
    private ExerciseRecordMapper exerciseRecordMapper;

    @Autowired
    private ExerciseInfoMapper exerciseInfoMapper;

    @Autowired
    private DietRecordMapper dietRecordMapper;

    @Autowired
    private FoodInfoMapper foodInfoMapper;

    @Autowired
    private CommunityPostMapper communityPostMapper;

    @Autowired
    private PostCommentMapper postCommentMapper;

    @Autowired
    private CallbackRegistryService callbackRegistryService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // 存储ZRDDS处理结果的Map，用于异步返回结果
    private final Map<String, Object> processingResults = new ConcurrentHashMap<>();

    /**
     * 获取处理结果
     */
    public Object getProcessingResult(String messageId) {
        return processingResults.remove(messageId); // 获取后删除，避免内存泄漏
    }

    /**
     * 检查是否有处理结果
     */
    public boolean hasProcessingResult(String messageId) {
        return processingResults.containsKey(messageId);
    }

    /**
     * 处理用户行为数据
     */
    public void handleUserAction(String data) {
        try {
            Map<String, Object> userAction = objectMapper.readValue(data, Map.class);
            String actionType = (String) userAction.get("actionType");

            // 安全地获取userId，可能为null
            Long userId = null;
            Object userIdObj = userAction.get("userId");
            if (userIdObj != null) {
                userId = ((Number) userIdObj).longValue();
            }

            log.info("收到用户行为数据: actionType={}, userId={}", actionType, userId);

            switch (actionType) {
                case "LOGIN":
                    handleUserLogin(userAction);
                    break;
                case "REGISTER":
                    handleUserRegister(userAction);
                    break;
                case "PROFILE_UPDATE":
                    handleProfileUpdate(userAction);
                    break;
                default:
                    log.warn("未知的用户行为类型: {}", actionType);
            }
        } catch (Exception e) {
            log.error("处理用户行为数据失败: {}", data, e);
        }
    }

    /**
     * 处理运动数据
     */
    public void handleExerciseData(String data) {
        try {
            Map<String, Object> exerciseData = objectMapper.readValue(data, Map.class);
            String actionType = (String) exerciseData.get("actionType");

            // 安全地获取userId，可能为null
            Long userId = null;
            Object userIdObj = exerciseData.get("userId");
            if (userIdObj != null) {
                userId = ((Number) userIdObj).longValue();
            }

            log.info("收到运动数据: actionType={}, userId={}", actionType, userId);

            switch (actionType) {
                case "START_EXERCISE":
                    handleStartExercise(exerciseData);
                    break;
                case "END_EXERCISE":
                    handleEndExercise(exerciseData);
                    break;
                case "REAL_TIME_DATA":
                    handleRealTimeExerciseData(exerciseData);
                    break;
                default:
                    log.warn("未知的运动数据类型: {}", actionType);
            }
        } catch (Exception e) {
            log.error("处理运动数据失败: {}", data, e);
        }
    }

    /**
     * 处理饮食记录数据
     */
    public void handleDietRecord(String data) {
        try {
            Map<String, Object> dietData = objectMapper.readValue(data, Map.class);
            String actionType = (String) dietData.get("actionType");

            // 安全地获取userId，可能为null
            Long userId = null;
            Object userIdObj = dietData.get("userId");
            if (userIdObj != null) {
                userId = ((Number) userIdObj).longValue();
            }

            log.info("收到饮食记录数据: actionType={}, userId={}", actionType, userId);

            switch (actionType) {
                case "ADD_FOOD":
                    handleAddFood(dietData);
                    break;
                case "NUTRITION_ANALYSIS":
                    handleNutritionAnalysis(dietData);
                    break;
                default:
                    log.warn("未知的饮食记录类型: {}", actionType);
            }
        } catch (Exception e) {
            log.error("处理饮食记录数据失败: {}", data, e);
        }
    }

    /**
     * 处理社区活动数据
     */
    public void handleCommunityActivity(String data) {
        try {
            Map<String, Object> communityData = objectMapper.readValue(data, Map.class);
            String actionType = (String) communityData.get("actionType");

            // 安全地获取userId，可能为null
            Long userId = null;
            Object userIdObj = communityData.get("userId");
            if (userIdObj != null) {
                userId = ((Number) userIdObj).longValue();
            }

            log.info("收到社区活动数据: actionType={}, userId={}", actionType, userId);

            switch (actionType) {
                case "CREATE_POST":
                    handleCreatePost(communityData);
                    break;
                case "ADD_COMMENT":
                    handleAddComment(communityData);
                    break;
                case "LIKE_POST":
                    handleLikePost(communityData);
                    break;
                default:
                    log.warn("未知的社区活动类型: {}", actionType);
            }
        } catch (Exception e) {
            log.error("处理社区活动数据失败: {}", data, e);
        }
    }

    // 用户行为处理方法
    private void handleUserLogin(Map<String, Object> userAction) {
        try {
            String username = (String) userAction.get("username");
            String password = (String) userAction.get("password");
            String messageId = userAction.get("messageId").toString();

            log.info("处理用户登录: {}", username);

            // 执行实际的登录业务逻辑
            if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
                log.warn("登录参数验证失败: username={}", username);
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "登录参数验证失败");

                // 同时支持旧的处理方式和新的回调方式
                processingResults.put(messageId, result);
                callbackRegistryService.executeCallback(messageId, result);
                return;
            }

            Long count = userMapper.judge(username, password);
            if (count > 0) {
                User user = userMapper.selectByUsername(username);
                log.info("用户登录成功: userId={}, username={}", user.getId(), username);

                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("message", "登录成功");
                result.put("user", user);

                // 同时支持旧的处理方式和新的回调方式
                processingResults.put(messageId, result);
                callbackRegistryService.executeCallback(messageId, result);
            } else {
                log.warn("用户名或密码错误: username={}", username);
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "用户名或密码错误");

                // 同时支持旧的处理方式和新的回调方式
                processingResults.put(messageId, result);
                callbackRegistryService.executeCallback(messageId, result);
            }
        } catch (Exception e) {
            log.error("处理用户登录失败", e);
            String messageId = userAction.get("messageId").toString();
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "登录处理失败: " + e.getMessage());

            // 同时支持旧的处理方式和新的回调方式
            processingResults.put(messageId, result);
            callbackRegistryService.executeCallback(messageId, result);
        }
    }

    private void handleUserRegister(Map<String, Object> userAction) {
        try {
            String username = (String) userAction.get("username");
            String password = (String) userAction.get("password");

            log.info("处理用户注册: {}", username);

            // 执行实际的注册业务逻辑
            if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
                log.warn("注册参数验证失败: username={}", username);
                return;
            }

            // 检查用户名是否已存在
            Long existingCount = userMapper.countByUsername(username);
            if (existingCount > 0) {
                log.warn("用户名已存在: username={}", username);
                return;
            }

            // 创建新用户
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setPassword(password);

            userMapper.insert(newUser);
            log.info("用户注册成功: userId={}, username={}", newUser.getId(), username);
        } catch (Exception e) {
            log.error("处理用户注册失败", e);
        }
    }

    private void handleProfileUpdate(Map<String, Object> userAction) {
        try {
            Long userId = ((Number) userAction.get("userId")).longValue();
            String height = (String) userAction.get("height");
            String weight = (String) userAction.get("weight");
            String gender = (String) userAction.get("gender");
            String birthday = (String) userAction.get("birthday");

            log.info("处理用户资料更新: userId={}", userId);

            // 执行实际的资料更新业务逻辑
            User user = userMapper.selectById(userId);
            if (user == null) {
                log.warn("用户不存在: userId={}", userId);
                return;
            }

            // 获取或创建用户资料
            UserProfile profile = userProfileMapper.selectByUserId(userId);
            if (profile == null) {
                profile = new UserProfile();
                profile.setUserId(userId);
            }

            // 更新资料
            if (height != null && !height.isEmpty()) {
                try {
                    profile.setHeight(Double.parseDouble(height));
                } catch (NumberFormatException e) {
                    log.warn("身高格式错误: {}", height);
                }
            }
            if (weight != null && !weight.isEmpty()) {
                try {
                    profile.setWeight(Double.parseDouble(weight));
                } catch (NumberFormatException e) {
                    log.warn("体重格式错误: {}", weight);
                }
            }
            profile.setGender(gender);
            if (birthday != null && !birthday.isEmpty()) {
                try {
                    profile.setBirthday(LocalDate.parse(birthday));
                } catch (Exception e) {
                    log.warn("生日格式错误: {}", birthday);
                }
            }

            // 保存资料
            profile.setCreatedAtIfNull();
            profile.setUpdatedAtIfNull();

            if (profile.getId() == null) {
                userProfileMapper.insert(profile);
            } else {
                userProfileMapper.updateByUserId(profile);
            }

            log.info("用户资料更新成功: userId={}", userId);
        } catch (Exception e) {
            log.error("处理用户资料更新失败", e);
        }
    }

    // 运动数据处理方法
    private void handleStartExercise(Map<String, Object> exerciseData) {
        try {
            Long userId = ((Number) exerciseData.get("userId")).longValue();
            Long exerciseId = ((Number) exerciseData.get("exerciseId")).longValue();
            String messageId = exerciseData.get("messageId").toString();

            log.info("处理开始运动: userId={}, exerciseId={}", userId, exerciseId);

            // 执行实际的开始运动业务逻辑
            ExerciseInfo exerciseInfo = exerciseInfoMapper.selectById(exerciseId);
            if (exerciseInfo == null) {
                log.warn("运动信息不存在: exerciseId={}", exerciseId);
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "运动信息不存在");

                // 同时支持旧的处理方式和新的回调方式
                processingResults.put(messageId, result);
                callbackRegistryService.executeCallback(messageId, result);
                return;
            }

            // 检查用户是否已有进行中的运动
            List<ExerciseRecord> ongoingRecords = exerciseRecordMapper.selectByUserIdAndStatus(userId, "进行中");
            if (!ongoingRecords.isEmpty()) {
                log.warn("用户已有进行中的运动: userId={}", userId);
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "用户已有进行中的运动");

                // 同时支持旧的处理方式和新的回调方式
                processingResults.put(messageId, result);
                callbackRegistryService.executeCallback(messageId, result);
                return;
            }

            // 创建运动记录
            ExerciseRecord exerciseRecord = new ExerciseRecord();
            exerciseRecord.setUserId(userId);
            exerciseRecord.setExerciseId(exerciseId);
            exerciseRecord.setStartTime(LocalDateTime.now());
            exerciseRecord.setStatus("进行中");
            exerciseRecord.setCreatedAtIfNull();

            exerciseRecordMapper.insert(exerciseRecord);
            log.info("开始运动成功: recordId={}, userId={}, exerciseId={}", exerciseRecord.getId(), userId, exerciseId);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "运动开始成功");
            result.put("data", exerciseRecord);

            // 同时支持旧的处理方式和新的回调方式
            processingResults.put(messageId, result);
            callbackRegistryService.executeCallback(messageId, result);
        } catch (Exception e) {
            log.error("处理开始运动失败", e);
            String messageId = exerciseData.get("messageId").toString();
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "开始运动失败: " + e.getMessage());

            // 同时支持旧的处理方式和新的回调方式
            processingResults.put(messageId, result);
            callbackRegistryService.executeCallback(messageId, result);
        }
    }

    private void handleEndExercise(Map<String, Object> exerciseData) {
        try {
            Long recordId = ((Number) exerciseData.get("recordId")).longValue();
            Double avgHeartRate = (Double) exerciseData.get("avgHeartRate");
            Double maxHeartRate = (Double) exerciseData.get("maxHeartRate");
            Double avgSpeed = (Double) exerciseData.get("avgSpeed");
            Double maxSpeed = (Double) exerciseData.get("maxSpeed");
            String messageId = exerciseData.get("messageId").toString();

            log.info("处理结束运动: recordId={}", recordId);

            // 执行实际的结束运动业务逻辑
            ExerciseRecord record = exerciseRecordMapper.selectById(recordId);
            if (record == null) {
                log.warn("运动记录不存在: recordId={}", recordId);
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "运动记录不存在");

                // 同时支持旧的处理方式和新的回调方式
                processingResults.put(messageId, result);
                callbackRegistryService.executeCallback(messageId, result);
                return;
            }

            if (!"进行中".equals(record.getStatus())) {
                log.warn("运动记录状态不正确: recordId={}, status={}", recordId, record.getStatus());
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "运动记录状态不正确");

                // 同时支持旧的处理方式和新的回调方式
                processingResults.put(messageId, result);
                callbackRegistryService.executeCallback(messageId, result);
                return;
            }

            // 设置结束时间和状态
            record.setEndTime(LocalDateTime.now());
            record.setStatus("已完成");
            record.setAvgHeartRate(avgHeartRate);
            record.setMaxHeartRate(maxHeartRate);
            record.setAvgSpeed(avgSpeed);
            record.setMaxSpeed(maxSpeed);

            // 计算运动时长
            record.calculateDuration();

            int updateResult = exerciseRecordMapper.update(record);
            if (updateResult <= 0) {
                log.error("更新运动记录失败: recordId={}", recordId);
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "更新运动记录失败");

                // 同时支持旧的处理方式和新的回调方式
                processingResults.put(messageId, result);
                callbackRegistryService.executeCallback(messageId, result);
                return;
            }

            log.info("结束运动成功: recordId={}", recordId);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "运动结束成功");
            result.put("data", record);

            // 同时支持旧的处理方式和新的回调方式
            processingResults.put(messageId, result);
            callbackRegistryService.executeCallback(messageId, result);
        } catch (Exception e) {
            log.error("处理结束运动失败", e);
            String messageId = exerciseData.get("messageId").toString();
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "结束运动失败: " + e.getMessage());

            // 同时支持旧的处理方式和新的回调方式
            processingResults.put(messageId, result);
            callbackRegistryService.executeCallback(messageId, result);
        }
    }

    private void handleRealTimeExerciseData(Map<String, Object> exerciseData) {
        try {
            Long userId = ((Number) exerciseData.get("userId")).longValue();
            Double heartRate = (Double) exerciseData.get("heartRate");
            Double speed = (Double) exerciseData.get("speed");

            log.debug("处理实时运动数据: userId={}, heartRate={}, speed={}", userId, heartRate, speed);

            // 获取用户进行中的运动记录
            List<ExerciseRecord> ongoingRecords = exerciseRecordMapper.selectByUserIdAndStatus(userId, "进行中");
            if (!ongoingRecords.isEmpty()) {
                ExerciseRecord record = ongoingRecords.get(0);
                // 这里可以更新实时数据，比如存储到缓存或临时表中
                log.debug("更新实时数据: recordId={}, heartRate={}, speed={}", record.getId(), heartRate, speed);
            }
        } catch (Exception e) {
            log.error("处理实时运动数据失败", e);
        }
    }

    // 饮食记录处理方法
    private void handleAddFood(Map<String, Object> dietData) {
        try {
            Long userId = ((Number) dietData.get("userId")).longValue();
            Long foodId = ((Number) dietData.get("foodId")).longValue();
            Double amount = ((Number) dietData.get("amount")).doubleValue();
            String mealType = (String) dietData.get("mealType");

            log.info("处理添加食物: userId={}, foodId={}, amount={}, mealType={}", userId, foodId, amount, mealType);

            // 执行实际的添加食物业务逻辑
            FoodInfo foodInfo = foodInfoMapper.selectById(foodId);
            if (foodInfo == null) {
                log.warn("食物信息不存在: foodId={}", foodId);
                return;
            }

            // 创建饮食记录
            DietRecord dietRecord = new DietRecord();
            dietRecord.setUserId(userId);
            dietRecord.setFoodId(foodId);
            dietRecord.setAmount(amount);
            dietRecord.setMealType(mealType);

            // 计算营养成分（按比例计算）
            double ratio = amount / 100.0;
            dietRecord.setTotalCalories(foodInfo.getCalories() * ratio);
            dietRecord.setTotalCarbohydrates(foodInfo.getCarbohydrates() * ratio);
            dietRecord.setTotalProtein(foodInfo.getProtein() * ratio);
            dietRecord.setTotalFat(foodInfo.getFat() * ratio);

            dietRecord.setCreatedAtIfNull();
            dietRecordMapper.insert(dietRecord);

            log.info("添加食物成功: recordId={}, userId={}, foodId={}", dietRecord.getId(), userId, foodId);
        } catch (Exception e) {
            log.error("处理添加食物失败", e);
        }
    }

    private void handleNutritionAnalysis(Map<String, Object> dietData) {
        try {
            Long userId = ((Number) dietData.get("userId")).longValue();
            String date = (String) dietData.get("date");

            log.info("处理营养分析: userId={}, date={}", userId, date);

            // 执行实际的营养分析业务逻辑
            LocalDateTime dateTime = LocalDateTime.parse(date);
            DietRecord summary = dietRecordMapper.getDailyNutritionSummary(userId, dateTime);
            if (summary != null) {
                log.info("营养分析成功: userId={}, totalCalories={}", userId, summary.getTotalCalories());
            } else {
                log.warn("营养分析失败: userId={}, date={}", userId, date);
            }
        } catch (Exception e) {
            log.error("处理营养分析失败", e);
        }
    }

    // 社区活动处理方法
    private void handleCreatePost(Map<String, Object> communityData) {
        try {
            Long userId = ((Number) communityData.get("userId")).longValue();
            String title = (String) communityData.get("title");
            String content = (String) communityData.get("content");

            log.info("处理创建帖子: userId={}, title={}", userId, title);

            // 执行实际的创建帖子业务逻辑
            CommunityPost post = new CommunityPost();
            post.setUserId(userId);
            post.setTitle(title);
            post.setContent(content);
            post.setCreatedAtIfNull();
            post.setUpdatedAtIfNull();

            communityPostMapper.insert(post);
            log.info("创建帖子成功: postId={}, userId={}", post.getId(), userId);
        } catch (Exception e) {
            log.error("处理创建帖子失败", e);
        }
    }

    private void handleAddComment(Map<String, Object> communityData) {
        try {
            Long userId = ((Number) communityData.get("userId")).longValue();
            Long postId = ((Number) communityData.get("postId")).longValue();
            String content = (String) communityData.get("content");
            String messageId = communityData.get("messageId").toString();

            log.info("处理添加评论: userId={}, postId={}", userId, postId);

            // 执行实际的添加评论业务逻辑
            PostComment comment = new PostComment();
            comment.setUserId(userId);
            comment.setPostId(postId);
            comment.setContent(content);
            comment.setCreatedAtIfNull();

            postCommentMapper.insert(comment);
            log.info("添加评论成功: commentId={}, userId={}, postId={}", comment.getId(), userId, postId);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "评论创建成功");
            result.put("data", comment);

            // 同时支持旧的处理方式和新的回调方式
            processingResults.put(messageId, result);
            callbackRegistryService.executeCallback(messageId, result);
        } catch (Exception e) {
            log.error("处理添加评论失败", e);
            String messageId = communityData.get("messageId").toString();
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "评论创建失败: " + e.getMessage());

            // 同时支持旧的处理方式和新的回调方式
            processingResults.put(messageId, result);
            callbackRegistryService.executeCallback(messageId, result);
        }
    }

    private void handleLikePost(Map<String, Object> communityData) {
        try {
            Long userId = ((Number) communityData.get("userId")).longValue();
            Long postId = ((Number) communityData.get("postId")).longValue();

            log.info("处理点赞帖子: userId={}, postId={}", userId, postId);

            // 执行实际的点赞业务逻辑
            // 这里可以实现点赞逻辑，比如在数据库中记录点赞关系
            // 由于当前数据库结构中没有点赞表，这里只是模拟点赞成功
            log.info("点赞帖子成功: userId={}, postId={}", userId, postId);
        } catch (Exception e) {
            log.error("处理点赞帖子失败", e);
        }
    }
}
