package org.example.sortingbenchmark.storage;

import org.example.sortingbenchmark.model.BenchmarkResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResultRepository extends JpaRepository<BenchmarkResult, Long> {

    List<BenchmarkResult> findByAlgorithm(String algorithm);

    List<BenchmarkResult> findByDataType(String dataType);

    List<BenchmarkResult> findByArraySize(int arraySize);

    @Query("SELECT br FROM BenchmarkResult br WHERE br.timestamp = " +
            "(SELECT MAX(br2.timestamp) FROM BenchmarkResult br2)")
    List<BenchmarkResult> findLatestResults();

    @Query("SELECT DISTINCT br.algorithm FROM BenchmarkResult br")
    List<String> findDistinctAlgorithms();

    @Query("SELECT DISTINCT br.dataType FROM BenchmarkResult br")
    List<String> findDistinctDataTypes();
}