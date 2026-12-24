package software.ulpgc.kata3.infrastructure.adapters.dtos;

import java.util.List;

public record PokemonListResponseDto(List<PokemonEntryDto> results) {}
