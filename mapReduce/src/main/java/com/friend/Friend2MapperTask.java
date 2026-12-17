package com.friend;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

import java.io.IOException;
import java.util.Arrays;

public class Friend2MapperTask extends Mapper<LongWritable, Text, Text, Text> {
    @Override
    protected void map(LongWritable key, Text value, Mapper<LongWritable, Text, Text, Text>.Context context) throws IOException, InterruptedException {
        String line = value.toString();
        if (line != null && !line.isEmpty()) {
            String[] split = line.split("\t");
            String[] friends = split[1].split("-");

            Arrays.sort(friends);

            for (int i = 0; i < friends.length; i++) {
                for (int j = i + 1; j < friends.length; j++) {
                    context.write(new Text(friends[i] + "-" + friends[j]), new Text(split[0]));
                }
            }

        }
    }
}
