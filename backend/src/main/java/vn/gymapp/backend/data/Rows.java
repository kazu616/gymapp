package vn.gymapp.backend.data;

import java.util.*;

final class Rows {
    private Rows(){}
    static Map<String,Object> of(Object... values){
        var row=new LinkedHashMap<String,Object>();for(int i=0;i<values.length;i+=2)row.put(values[i].toString(),values[i+1]);return row;
    }
}
