package main

import (
	"reflect"
	"testing"
)

func matricesEqual(a, b Matrix) bool {
	if len(a) != len(b) {
		return false
	}
	for r := range a {
		if len(a[r]) != len(b[r]) {
			return false
		}
		for c := range a[r] {
			if a[r][c].Cmp(b[r][c]) != 0 {
				return false
			}
		}
	}
	return true
}

func TestBuildJoltageSystem(t *testing.T) {
	machine := Machine{
		target: ".##.",
		buttons: []Button{
			{3}, {1, 3}, {2}, {2, 3}, {0, 2}, {0, 1},
		},
		joltage: []int{3, 5, 4, 7},
	}

	got := buildJoltageSystem(machine)

	want := Matrix{
		{rat(0), rat(0), rat(0), rat(0), rat(1), rat(1), rat(3)},
		{rat(0), rat(1), rat(0), rat(0), rat(0), rat(1), rat(5)},
		{rat(0), rat(0), rat(1), rat(1), rat(1), rat(0), rat(4)},
		{rat(1), rat(1), rat(0), rat(1), rat(0), rat(0), rat(7)},
	}

	if !matricesEqual(got, want) {
		t.Errorf("buildJoltageSystem() = %v, want %v", got, want)
	}
}

func TestToRREF(t *testing.T) {
	machine := Machine{
		target: ".##.",
		buttons: []Button{
			{3}, {1, 3}, {2}, {2, 3}, {0, 2}, {0, 1},
		},
		joltage: []int{3, 5, 4, 7},
	}

	m := buildJoltageSystem(machine)
	pivotCols := toRREF(m)

	wantPivots := []int{0, 1, 2, 4}
	if !reflect.DeepEqual(pivotCols, wantPivots) {
		t.Errorf("toRREF() pivotCols = %v, want %v", pivotCols, wantPivots)
	}

	want := Matrix{
		{rat(1), rat(0), rat(0), rat(1), rat(0), rat(-1), rat(2)},
		{rat(0), rat(1), rat(0), rat(0), rat(0), rat(1), rat(5)},
		{rat(0), rat(0), rat(1), rat(1), rat(0), rat(-1), rat(1)},
		{rat(0), rat(0), rat(0), rat(0), rat(1), rat(1), rat(3)},
	}

	if !matricesEqual(m, want) {
		t.Errorf("toRREF() matrix = %v, want %v", m, want)
	}
}

func TestMinJoltagePresses(t *testing.T) {
	machines := parse(example)

	want := []int{10, 12, 11}
	for i, m := range machines {
		got := minJoltagePresses(m)
		if got != want[i] {
			t.Errorf("minJoltagePresses(machines[%d]) = %d, want %d", i, got, want[i])
		}
	}
}
