package gov.epa.ccte.api.chemical.service;

import gov.epa.ccte.api.chemical.projection.chemicaldetail.CcdAssayDetails;
import gov.epa.ccte.api.chemical.projection.chemicaldetail.ChemicalDetailAllIds;
import gov.epa.ccte.api.chemical.projection.chemicaldetail.ChemicalDetailStandard2;
import gov.epa.ccte.api.chemical.repository.ChemicalDetailRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Slf4j
@Service
public class ChemicalDetailService {
    private final ChemicalDetailRepository detailRepository;

    public ChemicalDetailService(ChemicalDetailRepository detailRepository) {
        this.detailRepository = detailRepository;
    }


    public  <T> List<T> getChemicalDetailsForBatch(String[] ids, Class<T> tClass, String type) {

        if(type.equalsIgnoreCase("dtxsid"))
            return detailRepository.findByDtxsidInOrderByDtxsidAsc(ids, tClass);
        else
            return detailRepository.findByDtxcidInOrderByDtxcidAsc(ids, tClass);
    }

    public Page<?> getAllChemicals(Pageable pageable, String projection) {

        log.debug("pageable: " + pageable);
        Class<?> clazz;
        if (projection == null || projection.isBlank() || projection.isEmpty()) {
            clazz = ChemicalDetailStandard2.class;
        } else { 
            // anything other than empty?
            clazz = ChemicalDetailAllIds.class;
        }
        return detailRepository.findBy(pageable, clazz);
    }

    public Long maximumId(List<ChemicalDetailStandard2> data) {
        if(!data.isEmpty()){
            return (data.get(data.size()-1)).getId();
        }else{
            return 1L;
        }
    }

    public Long maximumId2(List<ChemicalDetailAllIds> data) {
        if(!data.isEmpty()){
            return (data.get(data.size()-1)).getId();
        }else{
            return 1L;
        }
    }

    public Long getTotalChemicals() {
        return detailRepository.count();
    }
    
    public List<CcdAssayDetails> getCcdAssayDetails(String[] dtxsids) {
        return detailRepository.getFullCcdAssayDetails(List.of(dtxsids));
    }
}
