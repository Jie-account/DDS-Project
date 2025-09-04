package com.team9.fitness.service;

import com.zrdds.simpleinterface.DDSIF;
import com.zrdds.domain.DomainParticipant;
import com.zrdds.domain.DomainParticipantFactory;
import com.zrdds.infrastructure.ReturnCode_t;
import com.zrdds.infrastructure.BytesDataWriter;
import com.zrdds.infrastructure.BytesTypeSupport;
import com.zrdds.infrastructure.Bytes;
import com.zrdds.infrastructure.BytesSeq;
import com.zrdds.infrastructure.BytesDataReader;
import com.zrdds.publication.DataWriter;
import com.zrdds.subscription.DataReader;
import com.zrdds.subscription.SimpleDataReaderListener;
import com.zrdds.infrastructure.SampleInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.io.File;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/**
 * ZRDDS管理器服务
 * 负责ZRDDS中间件的初始化、连接管理和基本操作
 */
@Service
public class ZRDDSManagerService {

    @Value("${zrdds.domain-id:0}")
    private int domainId;
    @Value("${zrdds.participant-id:1}")
    private int participantId;
    @Value("${zrdds.qos-profile:udp_dp}")
    private String qosProfile;
    @Value("${zrdds.qos-file:ZRDDS_QOS_PROFILES.xml}")
    private String qosFile;

    private static final Logger log = LoggerFactory.getLogger(ZRDDSManagerService.class);
    private boolean initialized = false;
    private DomainParticipant domainParticipant;
    private final Set<String> subscribedTopics = ConcurrentHashMap.newKeySet();
    // 存储主题和数据写入器的映射
    private final Map<String, BytesDataWriter> dataWriters = new ConcurrentHashMap<>();
    // 使用回调接口避免循环依赖
    private DataReceivedCallback dataReceivedCallback;

    /**
     * 初始化ZRDDS
     */
    @PostConstruct
    public void initialize() {
        try {
            log.info("开始初始化ZRDDS中间件...");

            // 加载ZRDDS库
            System.loadLibrary("ZRDDS_JAVA");

            // 获取QoS配置文件路径
            String qosFilePath = getQoSFilePath();

            // 初始化ZRDDS中间件
            DomainParticipantFactory factory = DDSIF.init(qosFilePath, "default");
            if (factory == null) {
                log.error("ZRDDS中间件初始化失败.");
                throw new RuntimeException("ZRDDS中间件初始化失败");
            }
            log.info("ZRDDS中间件初始化成功，使用QoS文件: {}，QoS配置: {}", qosFilePath, "default");

            // 创建域参与者
            domainParticipant = DDSIF.create_dp(domainId, qosProfile);
            if (domainParticipant == null) {
                throw new RuntimeException("创建域参与者失败");
            }

            initialized = true;
            log.info("ZRDDS中间件初始化成功 - DomainId: {}, ParticipantId: {}, QosProfile: {}",
                    domainId, participantId, qosProfile);

        } catch (Exception e) {
            log.error("ZRDDS中间件初始化失败", e);
            throw new RuntimeException("ZRDDS初始化失败", e);
        }
    }

    /**
     * 销毁ZRDDS资源
     */
    @PreDestroy
    public void destroy() {
        try {
            if (domainParticipant != null) {
                // 清理域参与者
                domainParticipant = null;
            }

            // 清理ZRDDS中间件
            DDSIF.Finalize();

            initialized = false;
            log.info("ZRDDS资源已清理");
        } catch (Exception e) {
            log.error("清理ZRDDS资源失败", e);
        }
    }

    /**
     * 检查是否已初始化
     */
    public boolean isInitialized() {
        return initialized && domainParticipant != null;
    }

    /**
     * 获取已订阅的主题
     */
    public Set<String> getSubscribedTopics() {
        return new HashSet<>(subscribedTopics);
    }

    /**
     * 添加订阅主题
     */
    public void addSubscribedTopic(String topicName) {
        subscribedTopics.add(topicName);
        log.info("添加订阅主题: {}", topicName);
    }

    /**
     * 移除订阅主题
     */
    public void removeSubscribedTopic(String topicName) {
        subscribedTopics.remove(topicName);
        log.info("移除订阅主题: {}", topicName);
    }

    /**
     * 创建或获取主题发布者
     */
    private BytesDataWriter createOrGetTopicPublisher(String topicName) {
        return dataWriters.computeIfAbsent(topicName, name -> {
            try {
                log.info("正在创建主题发布者: {}", name);

                // 使用ZRDDS的简化接口创建主题发布者
                // 使用BytesTypeSupport作为数据类型，使用默认QoS配置
                DataWriter writer = DDSIF.pub_topic(domainParticipant, name,
                        BytesTypeSupport.get_instance(), "reliable", null);

                if (writer == null) {
                    log.error("创建主题发布者失败: {}", name);
                    return null;
                }

                // 转换为BytesDataWriter
                BytesDataWriter bytesWriter = (BytesDataWriter) writer;
                log.info("成功创建主题发布者: {}", name);
                return bytesWriter;
            } catch (Exception e) {
                log.error("创建主题发布者失败: {}", name, e);
                return null;
            }
        });
    }

    /**
     * 发布数据到指定主题
     */
    public boolean publishData(String topicName, String data) {
        if (!isInitialized()) {
            log.warn("ZRDDS未初始化，无法发布数据");
            return false;
        }

        try {
            // 确保主题发布者已创建
            BytesDataWriter dataWriter = createOrGetTopicPublisher(topicName);
            if (dataWriter == null) {
                log.error("无法获取主题发布者: {}", topicName);
                // 尝试重新创建主题发布者
                dataWriters.remove(topicName);
                dataWriter = createOrGetTopicPublisher(topicName);
                if (dataWriter == null) {
                    log.error("重新创建主题发布者仍然失败: {}", topicName);
                    return false;
                }
            }

            // 使用ZRDDS的BytesWrite接口发布数据
            byte[] dataBytes = data.getBytes("UTF-8");
            ReturnCode_t result = DDSIF.BytesWrite(domainId, topicName, dataBytes, dataBytes.length);

            if (result == ReturnCode_t.RETCODE_OK) {
                log.info("数据已成功发布到ZRDDS主题 {}: {}", topicName, data);

                return true;
            } else {
                log.error("发布数据失败: topic={}, returnCode={}", topicName, result);
                return false;
            }
        } catch (Exception e) {
            log.error("发布数据失败: topic={}, data={}", topicName, data, e);
            return false;
        }
    }

    /**
     * 订阅主题
     */
    public boolean subscribeTopic(String topicName) {
        if (!isInitialized()) {
            log.warn("ZRDDS未初始化，无法订阅主题");
            return false;
        }

        try {
            // 使用ZRDDS简化接口订阅主题

            // 根据ZRDDS简化接口文档，使用sub_topic方法
            log.info("正在使用ZRDDS简化接口订阅主题: {}", topicName);

            // 创建BytesTypeSupport实例（使用静态方法get_instance()）
            com.zrdds.topic.TypeSupport typeSupport = BytesTypeSupport.get_instance();

            // 创建数据监听器（需要实现具体的监听器类）
            SimpleDataReaderListener dataListener = createDataListener(topicName);

            // 使用DDSIF.sub_topic方法订阅主题
            // 参数：DomainParticipant, topicName, TypeSupport, qosProfile, listener
            DataReader dataReader = DDSIF.sub_topic(
                    domainParticipant, topicName, typeSupport, "reliable", dataListener);

            if (dataReader != null) {
                // 订阅成功，添加主题到订阅列表
                addSubscribedTopic(topicName);

                // 启动数据接收线程，使用ZRDDS简化接口的数据读取方法
                if (dataReceivedCallback != null) {
                    startDataReceiver(topicName, dataReader);
                }

                log.info("成功订阅主题: {}", topicName);
                return true;
            } else {
                log.error("订阅主题失败: topic={}, DataReader为null", topicName);
                return false;
            }

        } catch (Exception e) {
            log.error("订阅主题失败: topic={}", topicName, e);
            return false;
        }
    }

    /**
     * 启动数据接收器
     */
    private void startDataReceiver(String topicName, DataReader dataReader) {
        Thread receiverThread = new Thread(() -> {
            try {
                log.info("启动ZRDDS简化接口数据接收器: topic={}", topicName);

                while (true) {
                    try {
                        Thread.sleep(100); // 更频繁的检查

                        // 实现真正的DataReader数据读取
                        // 注意：SimpleDataReaderListener会自动调用on_process_sample方法
                        // 这里不需要手动读取数据，只需要保持线程运行

                    } catch (InterruptedException e) {
                        log.info("数据接收器被中断: topic={}", topicName);
                        break;
                    } catch (Exception e) {
                        log.error("数据接收器异常: topic={}", topicName, e);
                    }
                }
            } catch (Exception e) {
                log.error("启动数据接收器失败: topic={}", topicName, e);
            }
        });
        receiverThread.setDaemon(true);
        receiverThread.setName("ZRDDS-DataReceiver-" + topicName);
        receiverThread.start();
        log.info("ZRDDS简化接口数据接收器已启动: topic={}", topicName);
    }

    /**
     * 取消订阅主题
     */
    public boolean unsubscribeTopic(String topicName) {
        if (!isInitialized()) {
            log.warn("ZRDDS未初始化，无法取消订阅主题");
            return false;
        }

        try {
            removeSubscribedTopic(topicName);
            log.info("成功取消订阅主题: {}", topicName);
            return true;
        } catch (Exception e) {
            log.error("取消订阅主题失败: {}", topicName, e);
            return false;
        }
    }

    /**
     * 设置数据接收回调
     */
    public void setDataReceivedCallback(DataReceivedCallback callback) {
        this.dataReceivedCallback = callback;
    }

    /**
     * 获取QoS配置文件路径
     */
    private String getQoSFilePath() {
        try {
            // 首先尝试使用项目根目录的文件（避免classpath路径问题）
            String projectRoot = System.getProperty("user.dir");
            String rootPath = projectRoot + File.separator + "ZRDDS_QOS_PROFILES.xml";
            File rootFile = new File(rootPath);
            if (rootFile.exists()) {
                log.info("使用项目根目录的QoS配置文件: {}", rootPath);
                return rootPath;
            }

            // 尝试使用lib目录下的文件
            String libPath = projectRoot + File.separator + "lib" + File.separator + "ZRDDS_QOS_PROFILES.xml";
            File libFile = new File(libPath);
            if (libFile.exists()) {
                log.info("使用lib目录的QoS配置文件: {}", libPath);
                return libPath;
            }

            // 最后尝试从classpath获取
            if (qosFile.startsWith("classpath:")) {
                String resourcePath = qosFile.substring("classpath:".length());
                java.net.URL resourceUrl = getClass().getClassLoader().getResource(resourcePath);
                if (resourceUrl != null) {
                    String filePath = resourceUrl.getPath();
                    // 处理URL编码问题
                    if (filePath.contains("%20")) {
                        filePath = URLDecoder.decode(filePath, StandardCharsets.UTF_8);
                    }

                    // 检查文件是否存在
                    File classpathFile = new File(filePath);
                    if (classpathFile.exists()) {
                        log.info("从classpath获取QoS配置文件: {}", filePath);
                        return filePath;
                    } else {
                        log.warn("classpath文件不存在: {}", filePath);
                    }
                } else {
                    log.warn("无法从classpath获取QoS配置文件: {}", resourcePath);
                }
            }

            log.error("无法找到QoS配置文件，尝试的路径: {}, {}", rootPath, libPath);
            throw new RuntimeException("无法找到QoS配置文件");

        } catch (Exception e) {
            log.error("获取QoS配置文件路径失败", e);
            throw new RuntimeException("获取QoS配置文件路径失败", e);
        }
    }

    /**
     * 创建数据监听器
     */
    private SimpleDataReaderListener createDataListener(String topicName) {
        return new SimpleDataReaderListener<Bytes, BytesSeq, BytesDataReader>() {
            @Override
            public void on_process_sample(DataReader dataReader, Bytes sample,
                    SampleInfo sampleInfo) {
                try {
                    // 根据示例代码，这里应该处理Bytes类型的数据
                    if (sample instanceof Bytes) {
                        Bytes bytes = (Bytes) sample;
                        String receivedData = new String(bytes.value.get_contiguous_buffer(), 0, bytes.value.length());

                        log.info("收到ZRDDS数据: topic={}, data={}", topicName, receivedData);

                        // 调用回调处理接收到的数据
                        if (dataReceivedCallback != null) {
                            dataReceivedCallback.onDataReceived(topicName, receivedData);
                        }
                    } else {
                        log.warn("收到未知类型的数据: topic={}, sampleType={}", topicName, sample.getClass().getName());
                    }
                } catch (Exception e) {
                    log.error("处理接收到的数据失败: topic={}", topicName, e);
                }
            }

            @Override
            public void on_data_arrived(DataReader dataReader, Object sample,
                    SampleInfo sampleInfo) {
                // 这个方法在示例代码中是自动生成的存根方法
                // 我们使用on_process_sample来处理数据
                // 注意：不要在这里重复处理数据，避免重复执行
            }
        };
    }
}
