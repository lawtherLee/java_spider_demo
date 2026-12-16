package com;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FileStatus;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.junit.Test;

import java.net.URI;

/**
 * 运行前把 NameNode 地址改成你虚拟机上的地址，
 * 或者在 IDEA 的 VM options 里加：-Dhdfs.uri=hdfs://<namenode-ip>:8020 -Dhdfs.user=root
 */
public class HdfsTest {

    private static final String HDFS_URI = System.getProperty("hdfs.uri", "hdfs://127.0.0.1:8020");
    private static final String HDFS_USER = System.getProperty("hdfs.user", "root");

    @Test
    public void test01() throws Exception {
        Configuration conf = new Configuration();
        // 客户端在集群外时，让 DataNode 返回主机名而不是私网 IP
        conf.set("dfs.client.use.datanode.hostname", "true");

        try (FileSystem fs = FileSystem.get(URI.create(HDFS_URI), conf, HDFS_USER)) {
            System.out.println("连接成功：" + fs.getUri());
            System.out.println("根目录：");
            for (FileStatus status : fs.listStatus(new Path("/"))) {
                System.out.println("  " + status.getPath());
            }
        }
    }
}
