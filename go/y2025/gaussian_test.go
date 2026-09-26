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

func TestToRREF(t *testing.T) {
	// the augmented system for machine 1 from the puzzle:
	// x4+x5=3, x1+x5=5, x2+x3+x4=4, x0+x1+x3=7
	m := Matrix{
		{rat(0), rat(0), rat(0), rat(0), rat(1), rat(1), rat(3)},
		{rat(0), rat(1), rat(0), rat(0), rat(0), rat(1), rat(5)},
		{rat(0), rat(0), rat(1), rat(1), rat(1), rat(0), rat(4)},
		{rat(1), rat(1), rat(0), rat(1), rat(0), rat(0), rat(7)},
	}

	pivotCols := m.toRREF()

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
