(ns clojurelings.destructuring1
  (:require [clojure.test :refer [deftest is]]))

;; Sequential destructuring unpacks vectors and sequences by position:
;; `(let [[first-el second-el & rest-els :as whole] coll] ...)`

;; TODO: Destructure `coll` in the parameter list to return a map:
;; `{:first a :second b :rest-count (count more) :total (count all)}`.
(defn summarize-seq [___]
  {:first a
   :second b
   :rest-count (count more)
   :total (count all)})

;; Don't change the tests below!
(deftest sequential-destructuring-test
  (is (= {:first 10 :second 20 :rest-count 3 :total 5}
         (summarize-seq [10 20 30 40 50])))
  (is (= {:first :x :second nil :rest-count 0 :total 1}
         (summarize-seq [:x]))))
