package com.rupeek.maidbooking_interview.domain.maid;

import java.util.List;
import java.util.Optional;

public interface MaidRepository {
    Maid save(Maid maid);
    Optional<Maid> findById(String id);
    List<Maid> findAll();
}
