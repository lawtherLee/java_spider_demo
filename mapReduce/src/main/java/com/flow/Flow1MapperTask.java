package com.flow;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

import java.io.IOException;

/**
 * 读取 wifi_log.dat，输出：手机号 -> 上下行包数和流量。
 * 每行 11 列，逗号分隔，列含义见 data/wifi_log.md。
 */
public class Flow1MapperTask extends Mapper<LongWritable, Text, Text, FlowBean> {

    @Override
    protected void map(LongWritable key, Text value, Context context) throws IOException, InterruptedException {
        String[] fields = value.toString().split(",");
        if (fields.length != 11) {
            return; // 空行或格式不对的行
        }

        String msisdn = fields[1];
        long upPackNum = Long.parseLong(fields[6]);
        long downPackNum = Long.parseLong(fields[7]);
        long upPayLoad = Long.parseLong(fields[8]);
        long downPayLoad = Long.parseLong(fields[9]);

        context.write(new Text(msisdn), new FlowBean(upPackNum, downPackNum, upPayLoad, downPayLoad));
    }
}
