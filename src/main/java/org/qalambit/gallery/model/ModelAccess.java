package org.qalambit.gallery.model;

import com.amazonaws.services.kms.model.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
@RequiredArgsConstructor
public class ModelAccess {
    private final ModelRepository modelRepository;


    public Model requireVisible(Long modelId, Long viewerId){

        Model m = modelRepository.findById(modelId)
                .orElseThrow( ()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Model not Found"));
        boolean owner = viewerId!=null && viewerId.equals(m.getOwner().getId());
        if(m.getVisibility() == Visibility.PRIVATE && !owner){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Model not Found");
        }

        return m;
    }

}
