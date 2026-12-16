package com.flow;

import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

import java.io.IOException;

public class FlowReducerTask extends Reducer<Text, FlowBean, Text, NullWritable> {
    @Override
    protected void reduce(Text key, Iterable<FlowBean> values, Reducer<Text, FlowBean, Text, NullWritable>.Context context) throws IOException, InterruptedException {

        long upFlow = 0;
        long downFlow = 0;
        long upTotalFlow = 0;
        long downTotalFlow = 0;

        for (FlowBean value : values) {
            upFlow += value.getUpPackNum();
            downFlow += value.getDownPackNum();
            upTotalFlow += value.getTotalPackNum();
            downTotalFlow += value.getTotalPayLoad();
        }

        String k3 = key.toString() + "\t" + upFlow + "\t" + downFlow + "\t" + upTotalFlow + "\t" + downTotalFlow;
        context.write(new Text(k3), NullWritable.get());
    }
}
