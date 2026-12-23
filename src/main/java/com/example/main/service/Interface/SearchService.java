package com.example.main.service.Interface;

import com.example.main.payload.SearchResultDto;
import java.util.List;

public interface SearchService {

    List<SearchResultDto> search(String query);
}