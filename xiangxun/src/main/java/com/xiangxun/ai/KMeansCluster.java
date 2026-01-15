package com.xiangxun.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * K-means聚类算法实现
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Component
public class KMeansCluster {
    private static final Logger log = LoggerFactory.getLogger(KMeansCluster.class);

    private static final int MAX_ITERATIONS = 100;
    private static final double EPSILON = 0.001;

    /**
     * 执行K-means聚类
     *
     * @param data 输入数据点列表
     * @param k 聚类数量
     * @return 聚类结果，每个元素是该类的数据点列表
     */
    public List<List<double[]>> cluster(List<double[]> data, int k) {
        if (data == null || data.isEmpty() || k <= 0 || k > data.size()) {
            throw new IllegalArgumentException("Invalid parameters for K-means clustering");
        }

        // 初始化聚类中心
        List<double[]> centroids = initializeCentroids(data, k);
        List<List<double[]>> clusters = new ArrayList<>();

        int iterations = 0;
        boolean converged = false;

        while (!converged && iterations < MAX_ITERATIONS) {
            // 分配数据点到最近的聚类中心
            clusters = assignToClusters(data, centroids);

            // 计算新的聚类中心
            List<double[]> newCentroids = calculateNewCentroids(clusters);

            // 检查是否收敛
            converged = hasConverged(centroids, newCentroids);
            centroids = newCentroids;
            iterations++;
        }

        log.info("K-means clustering completed in {} iterations", iterations);
        return clusters;
    }

    /**
     * 初始化聚类中心
     *
     * @param data 输入数据点列表
     * @param k 聚类数量
     * @return 初始化的聚类中心列表
     */
    private List<double[]> initializeCentroids(List<double[]> data, int k) {
        List<double[]> centroids = new ArrayList<>();
        Random random = new Random();

        // 随机选择k个数据点作为初始聚类中心
        for (int i = 0; i < k; i++) {
            centroids.add(data.get(random.nextInt(data.size())));
        }

        return centroids;
    }

    /**
     * 将数据点分配到最近的聚类中心
     *
     * @param data 输入数据点列表
     * @param centroids 聚类中心列表
     * @return 聚类结果
     */
    private List<List<double[]>> assignToClusters(List<double[]> data, List<double[]> centroids) {
        List<List<double[]>> clusters = new ArrayList<>();
        int k = centroids.size();

        // 初始化聚类列表
        for (int i = 0; i < k; i++) {
            clusters.add(new ArrayList<>());
        }

        // 分配每个数据点到最近的聚类中心
        for (double[] point : data) {
            int clusterIndex = findNearestCentroid(point, centroids);
            clusters.get(clusterIndex).add(point);
        }

        return clusters;
    }

    /**
     * 找到离给定点最近的聚类中心
     *
     * @param point 数据点
     * @param centroids 聚类中心列表
     * @return 最近的聚类中心索引
     */
    private int findNearestCentroid(double[] point, List<double[]> centroids) {
        int nearestIndex = 0;
        double minDistance = Double.MAX_VALUE;

        for (int i = 0; i < centroids.size(); i++) {
            double distance = calculateEuclideanDistance(point, centroids.get(i));
            if (distance < minDistance) {
                minDistance = distance;
                nearestIndex = i;
            }
        }

        return nearestIndex;
    }

    /**
     * 计算欧几里得距离
     *
     * @param point1 第一个数据点
     * @param point2 第二个数据点
     * @return 欧几里得距离
     */
    private double calculateEuclideanDistance(double[] point1, double[] point2) {
        if (point1.length != point2.length) {
            throw new IllegalArgumentException("Points must have the same dimension");
        }

        double sum = 0.0;
        for (int i = 0; i < point1.length; i++) {
            double diff = point1[i] - point2[i];
            sum += diff * diff;
        }

        return Math.sqrt(sum);
    }

    /**
     * 计算新的聚类中心
     *
     * @param clusters 聚类结果
     * @return 新的聚类中心列表
     */
    private List<double[]> calculateNewCentroids(List<List<double[]>> clusters) {
        List<double[]> centroids = new ArrayList<>();

        for (List<double[]> cluster : clusters) {
            if (cluster.isEmpty()) {
                continue;
            }

            int dimension = cluster.get(0).length;
            double[] centroid = new double[dimension];

            // 计算每个维度的平均值
            for (double[] point : cluster) {
                for (int i = 0; i < dimension; i++) {
                    centroid[i] += point[i];
                }
            }

            // 除以数据点数量得到平均值
            for (int i = 0; i < dimension; i++) {
                centroid[i] /= cluster.size();
            }

            centroids.add(centroid);
        }

        return centroids;
    }

    /**
     * 检查聚类是否收敛
     *
     * @param oldCentroids 旧的聚类中心
     * @param newCentroids 新的聚类中心
     * @return 是否收敛
     */
    private boolean hasConverged(List<double[]> oldCentroids, List<double[]> newCentroids) {
        if (oldCentroids.size() != newCentroids.size()) {
            return false;
        }

        for (int i = 0; i < oldCentroids.size(); i++) {
            double distance = calculateEuclideanDistance(oldCentroids.get(i), newCentroids.get(i));
            if (distance > EPSILON) {
                return false;
            }
        }

        return true;
    }
}
