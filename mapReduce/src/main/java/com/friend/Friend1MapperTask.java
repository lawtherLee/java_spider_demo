package com.friend;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

import java.io.IOException;

public class Friend1MapperTask extends Mapper<LongWritable, Text, Text, Text> {
    @Override
    protected void map(LongWritable key, Text value, Mapper<LongWritable, Text, Text, Text>.Context context) throws IOException, InterruptedException {
        String line = value.toString();
        if (line != null && !line.isEmpty()) {
            String[] split = line.split(":");
            String[] friends = split[1].split(",");
            for (String friend : friends) {
                context.write(new Text(friend), new Text(split[0]));
            }
        }
    }
}
