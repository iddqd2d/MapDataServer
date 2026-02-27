package com.location.client;

import com.location.client.vo.PeliasResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "pelias",
        url = "${pelias.url}"
)
public interface PeliasClient {

    @GetMapping("/search")
    PeliasResponse search(@RequestParam("text") String text,
                          @RequestParam("boundary.country") String boundaryCountry);
}
