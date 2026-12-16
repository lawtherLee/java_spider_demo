package com.flow;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.lib.input.TextInputFormat;
import org.apache.hadoop.mapreduce.lib.output.TextOutputFormat;

public class FlowJobMain {
    public static void main(String[] args) throws Exception {
        Job job = Job.getInstance(new Configuration(), "FlowJobMain");

//        job.setJarByClass(FlowJobMain.class);
        job.setInputFormatClass(TextInputFormat.class);
        TextInputFormat.addInputPath(job, new Path("/Users/apple/bigdata_parent/data/wifi_log.dat"));

        job.setMapperClass(Flow1MapperTask.class);

        job.setMapOutputKeyClass(Text.class);
        job.setMapOutputValueClass(FlowBean.class);

        job.setReducerClass(FlowReducerTask.class);
        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(NullWritable.class);

        job.setOutputFormatClass(TextOutputFormat.class);
        TextOutputFormat.setOutputPath(job, new Path("/Users/apple/bigdata_parent/data/out"));

        boolean flag = job.waitForCompletion(true);

        System.exit(flag ? 0 : 1);

    }
}
