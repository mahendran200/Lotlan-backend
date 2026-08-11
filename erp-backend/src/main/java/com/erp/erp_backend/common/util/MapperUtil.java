package com.erp.erp_backend.common.util;

import org.modelmapper.ModelMapper;

public class MapperUtil {

    private static final ModelMapper mapper = new ModelMapper();

    private MapperUtil() {
    }

    public static <D> D map(Object source, Class<D> destinationClass) {
        return mapper.map(source, destinationClass);
    }

}
