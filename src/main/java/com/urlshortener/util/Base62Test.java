package com.urlshortener.util;

public class Base62Test {

    public static void main(String[] args) {

        System.out.println(Base62Encoder.encode(0));
        System.out.println(Base62Encoder.encode(10));
        System.out.println(Base62Encoder.encode(61));
        System.out.println(Base62Encoder.encode(62));
        System.out.println(Base62Encoder.encode(125));
        System.out.println(Base62Encoder.encode(125000));
    }
}