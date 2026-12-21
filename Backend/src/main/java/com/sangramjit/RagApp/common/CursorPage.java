package com.sangramjit.RagApp.common;

import jdk.dynalink.linker.LinkerServices;

import java.util.List;

public record CursorPage<T>(List<T>items,
                            Long nextCursor,
                            boolean hasMore
                            ) {
}
