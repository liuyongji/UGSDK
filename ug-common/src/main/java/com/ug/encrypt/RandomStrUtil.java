package com.ug.encrypt;

import java.util.Random;

public class RandomStrUtil {

    private static String str="zxcvbnmlkjhgfdsaqwertyuiop1234567890";


    public static String getRandomString(int length){

        Random random=new Random();
        StringBuffer sb=new StringBuffer();
        //3. 长度为几就循环几次

        for(int i=0; i<length; ++i){

            //从62个的数字或字母中选择

            int number=random.nextInt(36);

            //将产生的数字通过length次承载到sb中

            sb.append(str.charAt(number));

        }

        //将承载的字符转换成字符串

        return sb.toString();

    }


}
