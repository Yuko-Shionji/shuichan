package com.fjnd.aquaculture.precision.breeding.algorithm;

import org.deeplearning4j.nn.conf.MultiLayerConfiguration;
import org.deeplearning4j.nn.conf.NeuralNetConfiguration;
import org.deeplearning4j.nn.conf.layers.DenseLayer;
import org.deeplearning4j.nn.conf.layers.OutputLayer;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.nn.weights.WeightInit;
import org.deeplearning4j.optimize.listeners.ScoreIterationListener;
import org.nd4j.linalg.activations.Activation;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.factory.Nd4j;
import org.nd4j.linalg.learning.config.Adam;
import org.nd4j.linalg.lossfunctions.LossFunctions;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * DQN智能体类 - 用于实现基于深度强化学习的智能投喂算法
 */
public class DQNAgent {

    private MultiLayerNetwork model;
    private double epsilon = 1.0; // 探索率
    private double epsilonMin = 0.01;
    private double epsilonDecay = 0.995;
    private double gamma = 0.9; // 折扣因子
    private double learningRate = 0.001;
    private int batchSize = 64;
    private int memorySize = 10000;
    private List<Experience> memory = new ArrayList<>();
    private Random random = new Random();
    
    private static final int STATE_SIZE = 4; // 状态空间维度: 鱼体规格、摄食率、水温、溶解氧
    private static final int ACTION_SIZE = 10; // 动作空间维度: 投喂量级别 (0.5-50kg，分10个级别)
    
    /**
     * 经验回放存储结构
     */
    private static class Experience {
        INDArray state;
        int action;
        double reward;
        INDArray nextState;
        boolean done;
        
        public Experience(INDArray state, int action, double reward, INDArray nextState, boolean done) {
            this.state = state;
            this.action = action;
            this.reward = reward;
            this.nextState = nextState;
            this.done = done;
        }
    }
    
    /**
     * 构造函数，初始化DQN模型
     */
    public DQNAgent() {
        buildModel();
    }
    
    /**
     * 构建神经网络模型
     */
    private void buildModel() {
        MultiLayerConfiguration config = new NeuralNetConfiguration.Builder()
                .seed(123)
                .weightInit(WeightInit.XAVIER)
                .updater(new Adam(learningRate))
                .list()
                .layer(0, new DenseLayer.Builder()
                        .nIn(STATE_SIZE)
                        .nOut(64)
                        .activation(Activation.RELU)
                        .build())
                .layer(1, new DenseLayer.Builder()
                        .nIn(64)
                        .nOut(32)
                        .activation(Activation.RELU)
                        .build())
                .layer(2, new OutputLayer.Builder(LossFunctions.LossFunction.MSE)
                        .nIn(32)
                        .nOut(ACTION_SIZE)
                        .activation(Activation.IDENTITY)
                        .build())
                .build();
        
        model = new MultiLayerNetwork(config);
        model.init();
        model.setListeners(new ScoreIterationListener(100));
    }
    
    /**
     * 选择动作 - epsilon-greedy策略
     */
    public int chooseAction(INDArray state) {
        if (random.nextDouble() <= epsilon) {
            // 随机选择动作
            return random.nextInt(ACTION_SIZE);
        }
        // 基于当前策略选择最优动作
        INDArray qValues = model.output(state);
        return Nd4j.argMax(qValues, 1).getInt(0);
    }
    
    /**
     * 将经验存储到回放缓冲区
     */
    public void remember(INDArray state, int action, double reward, INDArray nextState, boolean done) {
        if (memory.size() >= memorySize) {
            memory.remove(0); // 移除最旧的经验
        }
        memory.add(new Experience(state, action, reward, nextState, done));
    }
    
    /**
     * 从经验回放缓冲区中训练模型
     */
    public void replay() {
        if (memory.size() < batchSize) {
            return; // 经验不足，不训练
        }
        
        // 随机采样一批经验
        List<Experience> batch = new ArrayList<>();
        for (int i = 0; i < batchSize; i++) {
            int index = random.nextInt(memory.size());
            batch.add(memory.get(index));
        }
        
        // 准备训练数据
        INDArray states = Nd4j.create(batchSize, STATE_SIZE);
        INDArray targets = Nd4j.create(batchSize, ACTION_SIZE);
        
        for (int i = 0; i < batch.size(); i++) {
            Experience exp = batch.get(i);
            states.putRow(i, exp.state);
            
            // 计算目标Q值
            INDArray qValues = model.output(exp.state);
            INDArray nextQValues = model.output(exp.nextState);
            double maxNextQ = Nd4j.max(nextQValues).getDouble(0);
            
            double targetQ = exp.reward;
            if (!exp.done) {
                targetQ += gamma * maxNextQ;
            }
            
            INDArray target = qValues.dup();
            target.putScalar(i, exp.action, targetQ);
            targets.putRow(i, target);
        }
        
        // 训练模型
        model.fit(states, targets);
        
        // 更新探索率
        if (epsilon > epsilonMin) {
            epsilon *= epsilonDecay;
        }
    }
    
    /**
     * 将状态参数转换为INDArray
     */
    public INDArray stateToINDArray(double fishSize, double feedingRate, double waterTemperature, double dissolvedOxygen) {
        // 归一化状态值
        double[] normalizedState = {
            normalizeValue(fishSize, 5, 50), // 鱼体规格(5-50cm)
            normalizeValue(feedingRate, 0, 5), // 摄食率(0-5%)
            normalizeValue(waterTemperature, 10, 35), // 水温(10-35°C)
            normalizeValue(dissolvedOxygen, 2, 12) // 溶解氧(2-12mg/L)
        };
        return Nd4j.create(normalizedState).reshape(1, STATE_SIZE);
    }
    
    /**
     * 将动作索引转换为实际投喂量(kg)
     */
    public double actionToFeedingAmount(int action) {
        // 动作空间: 0.5-50kg，分10个级别
        double minAmount = 0.5;
        double maxAmount = 50.0;
        double step = (maxAmount - minAmount) / (ACTION_SIZE - 1);
        return minAmount + action * step;
    }
    
    /**
     * 归一化数值到[0,1]范围
     */
    private double normalizeValue(double value, double min, double max) {
        return Math.max(0.0, Math.min(1.0, (value - min) / (max - min)));
    }
    
    /**
     * 计算奖励值
     */
    public double calculateReward(double feedingAmount, double waterTemperature, double dissolvedOxygen, 
                                 double fishGrowthRate, double residualFeed) {
        // 饲料利用率最大化
        double feedUtilization = 1.0 / (1.0 + residualFeed);
        
        // 水温适宜度
        double tempScore = 1.0;
        if (waterTemperature < 15 || waterTemperature > 30) {
            tempScore = 0.3;
        } else if (waterTemperature < 20 || waterTemperature > 28) {
            tempScore = 0.7;
        }
        
        // 溶解氧适宜度
        double doScore = 1.0;
        if (dissolvedOxygen < 3) {
            doScore = 0.2;
        } else if (dissolvedOxygen < 5) {
            doScore = 0.6;
        }
        
        // 鱼生长率奖励
        double growthReward = fishGrowthRate * 10;
        
        // 残饵污染惩罚
        double pollutionPenalty = residualFeed * 5;
        
        // 综合奖励
        double totalReward = (feedUtilization + tempScore + doScore) * 0.2 + growthReward - pollutionPenalty;
        
        return Math.max(totalReward, -10.0); // 奖励下限-10
    }
    
    /**
     * 获取当前探索率
     */
    public double getEpsilon() {
        return epsilon;
    }
}
