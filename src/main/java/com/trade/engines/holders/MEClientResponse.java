package com.trade.engines.holders;

import com.trade.engines.types.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MEClientResponse {
    Arena arena;
    MemorySegment segment;
}
