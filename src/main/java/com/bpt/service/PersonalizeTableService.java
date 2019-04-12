package com.bpt.service;

import java.util.Arrays;
import java.util.List;
import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.PersonalizeTable;
import com.bpt.repository.PersonalizeColumnRepository;
import com.bpt.repository.PersonalizeConfigureRepository;
import com.bpt.repository.PersonalizeTableRepository;

@Service
public class PersonalizeTableService {

	@Autowired
	private PersonalizeTableRepository personalizeTableRepository;
	@Autowired
	private PersonalizeColumnRepository personalizeColumnRepository;
	@Autowired
	private PersonalizeConfigureRepository personalizeConfigureRepository;

	@PostConstruct
	private void initTable() {
		String[] tablesArray = new String[] { "f1dda356-8969-11e7-8868-005056be5fdf",
				"b2ab1fb3-896a-11e7-8868-005056be5fdf", "8d1afd2d-896a-11e7-8868-005056be5fdf",
				"dc25791c-8969-11e7-8868-005056be5fdf", "0ad63360-896a-11e7-8868-005056be5fdf",
				"4924447d-896a-11e7-8868-005056be5fdf", "fc6dd640-896a-11e7-8868-005056be5fdf",
				"34632693-896b-11e7-8868-005056be5fdf", "53022d2a-896b-11e7-8868-005056be5fdf",
				"791ec16a-896b-11e7-8868-005056be5fdf", "c23c3cc4-896b-11e7-8868-005056be5fdf",
				"01469b05-896d-11e7-8868-005056be5fdf", "fcc18aa9-896c-11e7-8868-005056be5fdf",
				"e72645b2-896d-11e7-8868-005056be5fdf", "0705a9a3-896e-11e7-8868-005056be5fdf",
				"2b069c1d-896e-11e7-8868-005056be5fdf", "498c80b4-896e-11e7-8868-005056be5fdf",
				"fd3021ad-896e-11e7-8868-005056be5fdf", "906d3492-896f-11e7-8868-005056be5fdf",
				"8c5db480-896f-11e7-8868-005056be5fdf", "d3d6f7f2-896f-11e7-8868-005056be5fdf",
				"cf2d7485-896f-11e7-8868-005056be5fdf", "1aa0eecc-8970-11e7-8868-005056be5fdf",
				"7a05171e-8970-11e7-8868-005056be5fdf", "7d8650ac-8970-11e7-8868-005056be5fdf",
				"b42904f3-8970-11e7-8868-005056be5fdf", "04e396d9-8971-11e7-8868-005056be5fdf",
				"245c1a6c-8971-11e7-8868-005056be5fdf", "87b51093-8971-11e7-8868-005056be5fdf",
				"27a1a241-8976-11e7-8868-005056be5fdf", "546c099b-8976-11e7-8868-005056be5fdf",
				"9ae53288-8976-11e7-8868-005056be5fdf", "dc07a308-8976-11e7-8868-005056be5fdf",
				"7baf4942-8977-11e7-8868-005056be5fdf", "7f3dc91d-8977-11e7-8868-005056be5fdf",
				"21432bdf-8978-11e7-8868-005056be5fdf", "64da5589-8978-11e7-8868-005056be5fdf",
				"9c0765b4-8978-11e7-8868-005056be5fdf", "c869f20a-8978-11e7-8868-005056be5fdf",
				"ef55934d-8978-11e7-8868-005056be5fdf", "1b34f1cd-8979-11e7-8868-005056be5fdf",
				"4072cc67-8979-11e7-8868-005056be5fdf", "8e8ffa9e-8979-11e7-8868-005056be5fdf",
				"b80a9deb-8979-11e7-8868-005056be5fdf", "db5c2c79-8979-11e7-8868-005056be5fdf",
				"0f9e4c25-897a-11e7-8868-005056be5fdf", "416dfa3e-897a-11e7-8868-005056be5fdf",
				"555e042e-8eef-11e7-8868-005056be5fdf", "7ba6c66a-8eef-11e7-8868-005056be5fdf",
				"2c19f852-92c7-11e7-8868-005056be5fdf", "9368c53b-92c7-11e7-8868-005056be5fdf",
				"b6165024-98f9-11e7-8868-005056be5fdf", "e33cb38a-992e-11e7-8868-005056be5fdf",
				"f74be267-99d9-11e7-8868-005056be5fdf", "0811e83b-9788-11e7-8868-005056be5fdf",
				"8600f9f8-b4b5-11e7-9a79-0894ef04d72b", "9c043299-b4b5-11e7-9a79-0894ef04d72b",
				"edbb7b9c-b544-11e7-8868-005056be5fdf", "80cf7404-b55f-11e7-8868-005056be5fdf",
				"b921a132-baba-11e7-8868-005056be5fdf", "6b28122d-bf70-11e7-8868-005056be5fdf",
				"9406253f-d0f8-11e7-8868-005056be5fdf", "17d8b2a7-775b-4eb0-ac5a-21064413b4a9",
				"95bd8f7c-bf80-41fa-8842-bc6f1ea3e8a0", "b897eafb-5736-11e8-aa2c-005056be5fdf",
				"ef55ttqd-8978-11e7-8868-005056be5fdf", "ef55234d-52514-33e7-8868-115056be5fdf",
				"18adb6c0-57ff-11e8-aa2c-005056be5fdf", "69cbe96b-276d-41bd-a0a5-12cb3c41295c",
				"c4070686-5e4a-11e8-aa2c-005056be5fdf", "8f828b16-7e8c-40f9-a827-96f4ed074d11",
				"92622997-46e5-4d92-89ce-f4ffd450b2df", "d6f59299-c669-4440-9bb9-2e85d95b744f",
				"b42904f3-8970-11e7-8878-005056be5fdf", "b42904f3-8970-11e7-8888-005056be5fdf",
				"b42904f3-8415-11e7-8868-005056be5fdf"};


		List<String> tables = Arrays.asList(tablesArray);
		List<PersonalizeTable> personalizeTables = personalizeTableRepository.findAll();
		for (PersonalizeTable personalizeTable : personalizeTables) {
			if (!tables.contains(personalizeTable.getCode()))
				delete(personalizeTable);
		}
	}

	public PersonalizeTable findById(Integer id) {
		return personalizeTableRepository.findById(id);
	}

	public PersonalizeTable findByCode(String code) {
		return personalizeTableRepository.findByCode(code);
	}

	public PersonalizeTable save(PersonalizeTable personalizeTable) {
		return personalizeTableRepository.save(personalizeTable);
	}

	public void delete(PersonalizeTable personalizeTable) {
		personalizeConfigureRepository.deleteByPersonalizeColumnPersonalizeTable(personalizeTable);
		personalizeColumnRepository.deleteByPersonalizeTable(personalizeTable);
		personalizeTableRepository.delete(personalizeTable);
	}
}
