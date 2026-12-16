package com.zookeeper;

import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.retry.ExponentialBackoffRetry;
import org.apache.zookeeper.CreateMode;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

public class ZookeeperTest {

    public static void main(String[] args) throws Exception {
        String connectString = "8.136.159.166:2181,223.4.146.222:2181,8.149.234.6:2181";
        ExponentialBackoffRetry retryPolicy = new ExponentialBackoffRetry(1000, 3);
        CuratorFramework zookeeperClient = CuratorFrameworkFactory.newClient(connectString, retryPolicy);

        zookeeperClient.start();
//        zookeeperClient.create().withMode(CreateMode.PERSISTENT).forPath("/test01");
        zookeeperClient.setData().forPath("/test01", "aaabbbbcccc".getBytes(StandardCharsets.UTF_8));
        zookeeperClient.close();
    }

}
