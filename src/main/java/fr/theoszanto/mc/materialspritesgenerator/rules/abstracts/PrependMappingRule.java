package fr.theoszanto.mc.materialspritesgenerator.rules.abstracts;

import fr.theoszanto.mc.materialspritesgenerator.rules.MappingRule;

public class PrependMappingRule extends MappingRule.Delegating {
	private final String prepend;

	public PrependMappingRule(MappingRule.Abstract delegate, String prepend) {
		super(delegate);
		this.prepend = prepend;
	}

	@Override
	public String process(String name) {
		return this.prepend + super.process(name);
	}
}
