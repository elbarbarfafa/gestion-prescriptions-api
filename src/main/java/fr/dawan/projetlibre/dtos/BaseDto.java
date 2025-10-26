package fr.dawan.projetlibre.dtos;

import java.io.Serial;
import java.io.Serializable;

import com.fasterxml.jackson.databind.PropertyNamingStrategies.SnakeCaseStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonNaming(SnakeCaseStrategy.class)
public class BaseDto implements Serializable {

	@Serial
	private static final long serialVersionUID = -7447788389971749048L;

}
