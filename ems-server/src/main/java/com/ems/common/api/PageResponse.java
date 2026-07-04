package com.ems.common.api;

import java.util.List;

public record PageResponse<T>(List<T> records, int pageNo, int pageSize, long total) {
}
