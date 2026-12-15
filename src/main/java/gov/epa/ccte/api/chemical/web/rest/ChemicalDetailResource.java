package gov.epa.ccte.api.chemical.web.rest;

import gov.epa.ccte.api.chemical.projection.chemicaldetail.*;
import gov.epa.ccte.api.chemical.service.ChemicalDetailService;
import gov.epa.ccte.api.chemical.service.SimilarSearchService;
import gov.epa.ccte.api.chemical.web.rest.errors.HigherNumberOfIdsException;
import gov.epa.ccte.api.chemical.web.rest.errors.IdentifierNotFoundException;
//import gov.epa.ccte.api.chemical.web.rest.requests.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Slf4j
@RestController
public class ChemicalDetailResource implements ChemicalDetailApi {

    private final ChemicalDetailService detailService;
    private final SimilarSearchService similarSearchService;

    @Value("${application.batch-size}")
    private Integer batchSize;

    private Long totalChemicals;

    ChemicalDetailResource(ChemicalDetailService detailService, SimilarSearchService similarSearchService) {
        this.detailService = detailService;
        this.similarSearchService = similarSearchService;
        totalChemicals = detailService.getTotalChemicals();
    }

    @Override
    public Page<?> getAllChemicalDetails(Pageable pageable, String projectionName) {
        log.debug("nextCursor: {}, totalChemicals = {}", pageable, totalChemicals);

        Pageable safePageable = sanitizePageable(pageable);
        
        return detailService.getAllChemicals(safePageable, projectionName);
    }

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "dtxsid");
    private static final int MAX_PAGE_SIZE = 1000;
    
    private Pageable sanitizePageable(Pageable pageable) {

        int safeSize = Math.min(pageable.getPageSize(), MAX_PAGE_SIZE);

        List<Sort.Order> validOrders = pageable.getSort().stream()
                .filter(order->ALLOWED_SORT_FIELDS.contains(order.getProperty()))
                .toList();

        // rollback to 'id ASC' if no provided sort
        Sort safeSort = validOrders.isEmpty() ? 
                Sort.by(Sort.Direction.ASC, "id") :
                Sort.by(validOrders);
        
        return PageRequest.of(
                pageable.getPageNumber(),
                safeSize,
                safeSort);
    }

    @Override
    public ChemicalDetailBase detailByDtxsid(String dtxsid, ChemicalDetailProjection projection) {
        log.debug("dtxsid = {}", dtxsid);

        List<?> data = getChemicalDetails(new String[]{dtxsid}, "dtxsid", projection);

        if (data.isEmpty()) {
            throw new IdentifierNotFoundException("dtxsid", dtxsid);
        } else {
            return (ChemicalDetailBase) data.get(0);
        }
    }

    @Override
    public List<Compact> detailBySmiles(String smiles) {
        final String decodedSmiles = java.net.URLDecoder.decode(smiles, java.nio.charset.StandardCharsets.UTF_8);
        log.debug("SMILES raw= {}, urldecoded= {}", smiles, decodedSmiles);

        List<Compact> data = similarSearchService.searchBySmiles(smiles);
        return data;
    }

    @Override
    public ChemicalDetailBase detailsByDtxcid(String dtxcid, ChemicalDetailProjection projection) {
        log.debug("dtxcid = {}", dtxcid);

        List<?> data = getChemicalDetails(new String[]{dtxcid}, "dtxcid", projection);

        if (data.isEmpty()) {
            throw new IdentifierNotFoundException("dtxcid", dtxcid);
        } else {
            return (ChemicalDetailBase) data.get(0);
        }
    }

    @Override
    public List<?> batchDtxsidSearch(String[] dtxsids, ChemicalDetailProjection projection) {

        log.debug("dtxsids = {}", dtxsids.length);

        if (dtxsids.length > batchSize) {
            throw new HigherNumberOfIdsException(dtxsids.length, batchSize, "dtxsid");
        }

        List<?> data = getChemicalDetails(dtxsids, "dtxsid", projection);
        log.debug("database return {}", data.size());

        return data;
    }

    @Override
    public List<?> batchDtxcidSearch(String[] dtxcids, ChemicalDetailProjection projection) {

        log.debug("dtxcids = {}", dtxcids.length);

        if (dtxcids.length > batchSize) {
            throw new HigherNumberOfIdsException(dtxcids.length, batchSize, "dtxcid");
        }

        List<?> data = getChemicalDetails(dtxcids, "dtxcid", projection);
        log.debug("database return {}", data.size());

        return data;
    }

    // Allocates ALL (optional) chemical detail projections to ALL chemical detail endpoints. Default is ChemicalDetailAll.class
    List<?> getChemicalDetails(String[] ids, String type, ChemicalDetailProjection projection) {
        return switch (projection) {
            case chemicaldetailall ->
                detailService.getChemicalDetailsForBatch(ids, ChemicalDetailAll.class, type);
            case chemicaldetailstandard ->
                detailService.getChemicalDetailsForBatch(ids, ChemicalDetailStandard.class, type);
            case chemicalidentifier ->
                detailService.getChemicalDetailsForBatch(ids, ChemicalIdentifier.class, type);
            case chemicalstructure ->
                detailService.getChemicalDetailsForBatch(ids, ChemicalStructure.class, type);
            case ntatoolkit ->
                detailService.getChemicalDetailsForBatch(ids, NtaToolkit.class, type);
            case ccdchemicaldetails ->
                detailService.getChemicalDetailsForBatch(ids, CcdChemicalDetails.class, type);
            case ccdassaydetails ->
                detailService.getCcdAssayDetails(ids);
            case compact ->
                detailService.getChemicalDetailsForBatch(ids, Compact.class, type);
        };
    }
}
